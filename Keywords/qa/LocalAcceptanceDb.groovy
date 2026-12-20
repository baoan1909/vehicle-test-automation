package qa

import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.concurrent.TimeUnit

/** Local PostgreSQL fixtures for states which the application cannot create on demand. */
class LocalAcceptanceDb {
    private static final String CONTAINER = 'vehicle-pgvector'

    static void requireLocal() {
        Support.check(URI.create(Support.api()).host in ['localhost','127.0.0.1'],
            'These disposable QA fixtures are restricted to the local application.')
    }

    private static String uuid(Object value) { "'${UUID.fromString(value.toString())}'::uuid" }

    private static String plate(Object value) {
        String result = value.toString()
        Support.check(result ==~ /[0-9A-Z.-]{4,20}/, 'Expected a generated QA plate.')
        return "'${result}'"
    }

    private static String at(OffsetDateTime value) { "timestamp with time zone '${value}'" }

    private static String apply(String sql) {
        requireLocal()
        Process process = new ProcessBuilder('docker', 'exec', '-i', CONTAINER,
            'sh', '-c', 'exec psql -X -q -At -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"')
            .redirectErrorStream(true).start()
        process.outputStream.withWriter('UTF-8') { it.write("SET statement_timeout = '10s';\n" + sql) }
        if (!process.waitFor(25, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            throw new PreconditionMissing('Local PostgreSQL did not respond to the QA fixture request.')
        }
        String output = process.inputStream.getText('UTF-8')
        if (process.exitValue() != 0) {
            String detail = output.readLines().find {
                it.contains('ERROR:') || it.contains('error:')
            } ?: 'unexpected exit from PostgreSQL'
            throw new IllegalStateException('QA fixture setup or cleanup failed: ' + Support.redact(detail))
        }
        return output.trim()
    }

    static void openForVehicle(Map car, String lotId, String sessionId) {
        apply("""INSERT INTO parking.parking_sessions
            (parking_session_id, vehicle_type_id, customer_id, customer_vehicle_id, parking_lot_id,
             license_plate_in, check_in_time, status)
            SELECT ${uuid(sessionId)}, vehicle_type_id, customer_id, customer_vehicle_id, ${uuid(lotId)},
              license_plate, now(), 'OPEN' FROM people.customer_vehicles
            WHERE customer_vehicle_id=${uuid(car.id)} AND brand LIKE 'QA Automation %';""")
    }

    static void removeSession(String sessionId) {
        apply("DELETE FROM parking.parking_sessions WHERE parking_session_id=${uuid(sessionId)};")
    }

    static void expiredForVehicle(Map car, String lotId, String ticketTypeId, String id) {
        apply("""INSERT INTO access_control.subscriptions
            (subscription_id, customer_id, customer_vehicle_id, parking_lot_id, ticket_type_id,
             effective_from, effective_to, requested_effective_from, status, price, physical_card_requested)
            SELECT ${uuid(id)}, customer_id, customer_vehicle_id, ${uuid(lotId)}, ${uuid(ticketTypeId)},
              current_date-32, current_date-2, current_date-32, 'EXPIRED', 0, false
            FROM people.customer_vehicles WHERE customer_vehicle_id=${uuid(car.id)} AND brand LIKE 'QA Automation %';""")
    }

    static void removeExpired(String id) {
        apply("DELETE FROM access_control.subscriptions WHERE subscription_id=${uuid(id)} AND status='EXPIRED';")
    }

    static Map dashboardFixture(String lotId, LocalDate day) {
        Map ids = [closed:UUID.randomUUID().toString(), open:UUID.randomUUID().toString(),
            paid:UUID.randomUUID().toString(), unpaid:UUID.randomUUID().toString(),
            wallet:UUID.randomUUID().toString(), topup:UUID.randomUUID().toString()]
        String start = at(day.atTime(9, 0).atOffset(java.time.ZoneOffset.ofHours(7)))
        String end = at(day.atTime(10, 0).atOffset(java.time.ZoneOffset.ofHours(7)))
        apply("""BEGIN;
            INSERT INTO parking.parking_sessions (parking_session_id, vehicle_type_id, parking_lot_id,
                license_plate_in, check_in_time, check_out_time, status)
            SELECT entry.session_id, vehicle.vehicle_type_id, lot.parking_lot_id, entry.plate, ${start},
                entry.closed_at, entry.status
            FROM parking.parking_lots lot
            CROSS JOIN LATERAL (
                SELECT vehicle_type_id FROM catalog.vehicle_types ORDER BY vehicle_type_id LIMIT 1
            ) vehicle
            CROSS JOIN (VALUES
                (${uuid(ids.closed)}, ${plate(UseCaseData.plate())}, ${end}, 'CLOSED'),
                (${uuid(ids.open)}, ${plate(UseCaseData.plate())}, NULL, 'OPEN')
            ) entry(session_id, plate, closed_at, status)
            WHERE lot.parking_lot_id=${uuid(lotId)} AND lot.name LIKE 'QA Automation %';
            INSERT INTO billing.invoices (invoice_id, invoice_no, parking_lot_id, parking_session_id,
                amount, final_amount, status, paid_at, purpose)
            VALUES (${uuid(ids.paid)}, 'QA-${ids.paid}', ${uuid(lotId)}, ${uuid(ids.closed)}, 30000, 30000, 'PAID', ${end}, 'PARKING_SESSION'),
                (${uuid(ids.unpaid)}, 'QA-${ids.unpaid}', ${uuid(lotId)}, ${uuid(ids.open)}, 45000, 45000, 'UNPAID', NULL, 'PARKING_SESSION');
            INSERT INTO billing.wallets (wallet_id, owner_type, organization_id, wallet_purpose, available_balance)
            SELECT ${uuid(ids.wallet)}, 'ORGANIZATION', lot.organization_id, 'QA-${ids.wallet.take(20)}', 75000
            FROM parking.parking_lots lot WHERE lot.parking_lot_id=${uuid(lotId)} AND lot.name LIKE 'QA Automation %';
            INSERT INTO billing.wallet_topup_orders (topup_order_id, wallet_id, amount, status,
                transaction_ref, expires_at, completed_at, idempotency_key)
            VALUES (${uuid(ids.topup)}, ${uuid(ids.wallet)}, 75000, 'COMPLETED', 'QA-${ids.topup}',
                ${end} + interval '10 minutes', ${end}, '${ids.topup}');
            COMMIT;""")
        return ids
    }

    static boolean reservationLinked(String reservationId, String sessionId) {
        return apply("""SELECT count(*) FROM parking.customer_reservations
            WHERE reservation_id=${uuid(reservationId)} AND parking_session_id=${uuid(sessionId)}
            AND status='CHECKED_IN' AND checked_in_at IS NOT NULL;""") == '1'
    }

    static void removeGuestReport(String marker) {
        Support.check(marker ==~ /qa[0-9a-f]{10,40}/, 'Expected a generated guest-support marker.')
        apply("DELETE FROM operations.guest_support_requests WHERE title='QA Guest Support ${marker}' AND email='${marker}@example.invalid';")
    }

    static void addFailedCheckoutPayment(String paymentId, String visitId, String invoiceId, String qaPlate) {
        String inserted = apply("""INSERT INTO billing.payments
            (payment_id, invoice_id, payment_method, amount, status, failure_reason, note, fund_custody)
            SELECT ${uuid(paymentId)}, invoice.invoice_id, 'VNPAY', invoice.final_amount, 'FAILED',
                'QA simulated decline', 'QA checkout failure fixture', 'PLATFORM'
            FROM billing.invoices invoice
            JOIN parking.parking_sessions session ON session.parking_session_id=invoice.parking_session_id
            WHERE invoice.invoice_id=${uuid(invoiceId)} AND session.parking_session_id=${uuid(visitId)}
                AND session.license_plate_in=${plate(qaPlate)}
                AND invoice.purpose='PARKING_SESSION' AND invoice.status='UNPAID'
                AND session.status='OPEN'
            RETURNING payment_id;""")
        Support.check(inserted == paymentId, 'The generated QA checkout invoice was not eligible for a failed payment fixture.')
    }

    static int checkoutEventCount(String sessionId) {
        return Integer.parseInt(apply("""SELECT count(*) FROM parking.parking_events
            WHERE parking_session_id=${uuid(sessionId)} AND event_type='CHECK_OUT';"""))
    }

    static boolean hasCheckoutEvent(String sessionId) {
        return checkoutEventCount(sessionId) > 0
    }

    static void removeFailedCheckoutPayment(String paymentId) {
        apply("""DELETE FROM billing.payments WHERE payment_id=${uuid(paymentId)}
            AND status='FAILED' AND note='QA checkout failure fixture';""")
    }

    static Map findGuestReservation(String parkingLotId, String qaPlate, OffsetDateTime createdAfter) {
        String row = apply("""SELECT json_build_object(
            'id', reservation.reservation_id, 'status', reservation.status,
            'deadline', to_char(reservation.payment_hold_expires_at AT TIME ZONE 'UTC',
                'YYYY-MM-DD"T"HH24:MI:SS') || 'Z',
            'holdSeconds', EXTRACT(EPOCH FROM reservation.payment_hold_expires_at - reservation.created_at),
            'invoice', invoice.status)::text
            FROM parking.customer_reservations reservation
            JOIN billing.invoices invoice ON invoice.invoice_id=reservation.invoice_id
            WHERE reservation.parking_lot_id=${uuid(parkingLotId)} AND reservation.customer_id IS NULL
                AND regexp_replace(upper(reservation.license_plate),'[^A-Z0-9]','','g')=${plate(qaPlate)}
                AND reservation.created_at >= ${at(createdAfter)};""")
        return row ? Support.parse(row) : [:]
    }

    static void expireReservationHold(String id) {
        apply("UPDATE parking.customer_reservations SET payment_hold_expires_at=now()-interval '1 minute' WHERE reservation_id=${uuid(id)} AND status='PENDING_PAYMENT';")
    }

    static void removeDashboardFixture(Map ids) {
        apply("""BEGIN;
          DELETE FROM billing.wallet_topup_orders WHERE topup_order_id=${uuid(ids.topup)};
          DELETE FROM billing.wallets WHERE wallet_id=${uuid(ids.wallet)};
          DELETE FROM billing.invoices WHERE invoice_id IN (${uuid(ids.paid)}, ${uuid(ids.unpaid)});
          DELETE FROM parking.parking_sessions WHERE parking_session_id IN (${uuid(ids.closed)}, ${uuid(ids.open)});
          COMMIT;""")
    }

    static Map createSupportActionFixture(String account, String conversation, String category) {
        Map data = [confirm:UUID.randomUUID().toString(), denied:UUID.randomUUID().toString(),
            expired:UUID.randomUUID().toString(), owner:account, conversation:conversation, category:category,
            title:'QA support action ' + Support.unique(), content:'Phiếu QA xác minh nội dung đã được lưu trong đề xuất.']
        Support.check(data.title ==~ /QA support action QA[0-9A-F]+/, 'Unexpected marker for QA support action.')
        String inserted = apply("""INSERT INTO ai.ai_tool_calls
            (tool_call_id,tool_name,status,idempotency_key,conversation_id,requested_by,tool_type,argument_payload_redacted,expires_at)
            SELECT entry.id,'create_support_ticket','AWAITING_CONFIRMATION',entry.id::text,
              chat.conversation_id,chat.owner_account_id,'WRITE',
              jsonb_build_object('categoryId',${uuid(category)}::text,'title','${data.title}','content','${data.content}'),
              now()+entry.expiry
            FROM operations.chat_conversations chat
            CROSS JOIN (VALUES (${uuid(data.confirm)}, interval '15 minutes'),
              (${uuid(data.denied)}, interval '15 minutes'),(${uuid(data.expired)}, interval '-1 minute')) entry(id,expiry)
            WHERE chat.conversation_id=${uuid(conversation)} AND chat.owner_account_id=${uuid(account)}
              AND chat.conversation_type='ASSISTANT_SUPPORT'
            RETURNING tool_call_id;""")
        Support.check(inserted.readLines().size() == 3, 'Không tạo đủ ba đề xuất QA trong hội thoại của chủ tài khoản thử.')
        return data
    }

    static List supportActionTickets(Map data) {
        String ids = [data.confirm,data.denied,data.expired].collect { uuid(it) }.join(',')
        String result = apply("""SELECT COALESCE(jsonb_agg(jsonb_build_object(
                'id',support_ticket_id,'requester',requester_account_id,'category',category_id,
                'title',title,'content',content) ORDER BY support_ticket_id),'[]'::jsonb)::text
            FROM operations.support_tickets WHERE idempotency_key IN (SELECT id::text FROM unnest(ARRAY[${ids}]) id);""")
        return (List)Support.parse(result).value
    }

    static void removeSupportActionFixture(Map data) {
        String ids = [data.confirm,data.denied,data.expired].collect { uuid(it) }.join(',')
        apply("""BEGIN;
            UPDATE operations.chat_conversations owner
            SET last_message_id=(SELECT msg.message_id FROM operations.chat_messages msg
                WHERE msg.conversation_id=owner.conversation_id AND
                NOT (COALESCE(msg.related_schema,'')='ai' AND COALESCE(msg.related_table,'')='ai_tool_calls' AND
                COALESCE(msg.related_id IN (${ids}),false))
                ORDER BY msg.created_at DESC,msg.message_id DESC LIMIT 1),
                last_message_at=(SELECT MAX(msg.created_at) FROM operations.chat_messages msg
                WHERE msg.conversation_id=owner.conversation_id AND
                NOT (COALESCE(msg.related_schema,'')='ai' AND COALESCE(msg.related_table,'')='ai_tool_calls' AND
                COALESCE(msg.related_id IN (${ids}),false)))
            WHERE owner.conversation_id=${uuid(data.conversation)}
              AND owner.last_message_id IN (SELECT msg.message_id FROM operations.chat_messages msg
                  WHERE msg.conversation_id=owner.conversation_id AND msg.related_schema='ai'
                  AND msg.related_table='ai_tool_calls' AND msg.related_id IN (${ids}));
            DELETE FROM operations.chat_messages
                WHERE conversation_id=${uuid(data.conversation)} AND related_schema='ai'
                  AND related_table='ai_tool_calls' AND related_id IN (${ids});
            DELETE FROM operations.support_tickets
                WHERE requester_account_id=${uuid(data.owner)} AND source_conversation_id=${uuid(data.conversation)}
                  AND idempotency_key IN (SELECT id::text FROM unnest(ARRAY[${ids}]) id)
                  AND title LIKE 'QA support action %';
            DELETE FROM ai.ai_tool_calls WHERE tool_call_id IN (${ids})
                AND requested_by=${uuid(data.owner)} AND conversation_id=${uuid(data.conversation)};
            COMMIT;""")
    }


    static void bindDisposableRole(Map binding) {
        boolean allowed = QaPrerequisites.pool().accounts.any { alias, worker ->
            alias.toString() in ['qa_employee_001','qa_employee_002','qa_employee_003'] &&
                worker.authorizedByUser == true && binding.account == worker.accountId
        }
        Support.check(allowed,
            'Chỉ gán vai trò tạm vào nhân viên QA đã được cho phép.')
        String updated = apply("""UPDATE iam.accounts account SET role_id=${uuid(binding.qaRole)}
            FROM iam.roles prior, iam.roles target
            WHERE account.account_id=${uuid(binding.account)} AND account.status='ACTIVE'
                AND account.role_id=${uuid(binding.original)} AND prior.role_id=account.role_id AND prior.code='EMPLOYEE'
                AND target.role_id=${uuid(binding.qaRole)} AND target.is_system=false AND target.code LIKE 'QA%'
            RETURNING account.account_id;""")
        Support.check(updated == binding.account, 'Không gán được vai trò tạm cho nhân viên QA.')
    }

    static void restoreDisposableRole(Map binding) {
        apply("""UPDATE iam.accounts account SET role_id=${uuid(binding.original)}
            FROM iam.roles prior, iam.roles target
            WHERE account.account_id=${uuid(binding.account)} AND account.role_id=${uuid(binding.qaRole)}
                AND prior.role_id=${uuid(binding.original)} AND prior.code='EMPLOYEE'
                AND target.role_id=account.role_id AND target.is_system=false AND target.code LIKE 'QA%';""")
        String restored = apply("SELECT role_id FROM iam.accounts WHERE account_id=${uuid(binding.account)};")
        Support.check(restored == binding.original, 'Vai trò gốc của nhân viên QA chưa được khôi phục.')
    }


    static List qaConversationTickets(Map turn) {
        Support.check(turn.title ==~ /QA support action QA[0-9A-F]+/, 'Unexpected ticket marker.')
        String rows = apply("""SELECT COALESCE(jsonb_agg(jsonb_build_object('title',title,'content',content,
            'requester',requester_account_id,'category',category_id)),'[]'::jsonb)::text
            FROM operations.support_tickets WHERE source_conversation_id=${uuid(turn.conversation)}
            AND requester_account_id=${uuid(turn.account)} AND title='${turn.title}';""")
        return (List)Support.parse(rows).value
    }

    static void removeQaAssistantTurn(Map turn) {
        String conversation = uuid(turn.conversation)
        String input = uuid(turn.message)
        String account = uuid(turn.account)
        String ticketCleanup = ''
        if (turn.title && turn.title ==~ /QA support action QA[0-9A-F]+/) {
            ticketCleanup = """DELETE FROM operations.support_tickets
                WHERE requester_account_id=${account} AND source_conversation_id=${conversation}
                  AND title='${turn.title}';"""
        }
        apply("""BEGIN;
            ${ticketCleanup}
            DELETE FROM ai.ai_retrieval_audits audit
            WHERE (audit.input_message_id=${input} OR audit.run_id IN (
                SELECT run_id FROM ai.ai_runs WHERE input_message_id=${input}))
                AND EXISTS (SELECT 1 FROM operations.chat_messages msg
                  JOIN operations.chat_conversations chat USING(conversation_id)
                  WHERE msg.message_id=${input} AND chat.conversation_id=${conversation}
                    AND chat.owner_account_id=${account} AND chat.conversation_type='ASSISTANT_SUPPORT');
            DELETE FROM operations.chat_messages message
            WHERE message.conversation_id=${conversation}
                AND (message.message_id=${input} OR message.reply_to_message_id=${input})
                AND EXISTS (SELECT 1 FROM operations.chat_conversations chat
                    WHERE chat.conversation_id=${conversation} AND chat.owner_account_id=${account}
                        AND chat.conversation_type='ASSISTANT_SUPPORT');
            UPDATE operations.chat_conversations chat
            SET last_message_id=(SELECT message_id FROM operations.chat_messages msg
                WHERE msg.conversation_id=chat.conversation_id ORDER BY msg.created_at DESC,msg.message_id DESC LIMIT 1),
                last_message_at=(SELECT MAX(created_at) FROM operations.chat_messages msg
                    WHERE msg.conversation_id=chat.conversation_id)
            WHERE chat.conversation_id=${conversation} AND chat.owner_account_id=${account}
              AND chat.conversation_type='ASSISTANT_SUPPORT' AND chat.last_message_id IS NULL;
            COMMIT;""")
    }

    static void endTemporaryQaAssignment(Map assignment) {
        Support.check(QaPrerequisites.pool().accounts.any { alias, worker ->
            alias.toString().startsWith('qa_employee_') && worker.authorizedByUser == true &&
                worker.employeeId == assignment.employee
        }, 'Employee assignment cleanup requires a pinned QA employee.')
        apply("""UPDATE people.employee_parking_lot_assignments
            SET status='ENDED', effective_to=GREATEST(now(),effective_from+interval '1 second'),
                end_reason='QA automation cleanup',updated_at=now()
            WHERE assignment_id=${uuid(assignment.id)} AND employee_id=${uuid(assignment.employee)}
              AND parking_lot_id=${uuid(assignment.lot)} AND assignment_type='TEMPORARY'
              AND status IN ('ACTIVE','SCHEDULED');""")
    }


    static void setDisposableQaSpaceMaintenance(String lotId, String spaceId) {
        String updated = apply("""UPDATE parking.parking_spaces space SET status='MAINTENANCE'
            FROM parking.zones zone, parking.parking_lots lot
            WHERE space.parking_space_id=${uuid(spaceId)} AND space.zone_id=zone.zone_id
               AND lot.parking_lot_id=zone.parking_lot_id AND lot.parking_lot_id=${uuid(lotId)}
               AND lot.name LIKE 'QA Automation QA%' RETURNING space.parking_space_id;""")
        Support.check(updated == spaceId, 'Expected an isolated QA parking space.')
    }

    static void closeSyntheticVisit(String visitId,String qaPlate,String lotId,String cardId) {
        apply("""BEGIN;
            UPDATE parking.parking_sessions session
                SET status='CANCELLED',check_out_time=now()
                FROM parking.parking_lots lot
                WHERE lot.parking_lot_id=session.parking_lot_id AND lot.name LIKE 'QA Automation QA%'
                   AND session.parking_session_id=${uuid(visitId)} AND session.parking_lot_id=${uuid(lotId)}
                   AND session.card_id=${uuid(cardId)} AND session.license_plate_in=${plate(qaPlate)}
                   AND session.status='OPEN';
            UPDATE access_control.cards card SET status='AVAILABLE'
                WHERE card.card_id=${uuid(cardId)} AND card.parking_lot_id=${uuid(lotId)}
                   AND EXISTS (SELECT 1 FROM parking.parking_sessions session
                   JOIN parking.parking_lots lot USING(parking_lot_id)
                   WHERE session.parking_session_id=${uuid(visitId)} AND session.card_id=card.card_id
                      AND session.status='CANCELLED' AND lot.name LIKE 'QA Automation QA%');
            COMMIT;""")
    }

    static boolean subscriptionHasActiveSpace(String subscriptionId,String spaceId) {
        return apply("""SELECT EXISTS (SELECT 1 FROM parking.parking_space_allocations
            WHERE subscription_id=${uuid(subscriptionId)} AND parking_space_id=${uuid(spaceId)}
              AND allocation_status='ACTIVE');""") == 't'
    }

    static void prepareQaSubscriptionExpiry(String subscriptionId,String vehicleId) {
        String updated = apply("""UPDATE access_control.subscriptions subscription
            SET effective_from=LEAST(subscription.effective_from,(now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date-2),
                effective_to=(now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date-1
            FROM people.customer_vehicles vehicle
            WHERE subscription.subscription_id=${uuid(subscriptionId)} AND subscription.status='ACTIVE'
              AND vehicle.customer_vehicle_id=subscription.customer_vehicle_id
              AND vehicle.customer_vehicle_id=${uuid(vehicleId)} AND vehicle.brand LIKE 'QA Automation %'
              AND NOT EXISTS (SELECT 1 FROM parking.parking_sessions session
                WHERE session.subscription_id=subscription.subscription_id AND session.status='OPEN')
            RETURNING subscription.subscription_id;""")
        Support.check(updated == subscriptionId,'Không thể chuẩn bị hết hạn cho vé QA do ca này tạo.')
    }


    static Map moveQaReservationPaymentBack(String reservationId,String sessionId,String qaPlate) {
        String result = apply("""UPDATE parking.customer_reservations reservation
            SET paid_at=now()-interval '25 hours'
            FROM parking.parking_sessions session
            WHERE reservation.reservation_id=${uuid(reservationId)}
                AND reservation.parking_session_id=${uuid(sessionId)}
                AND session.parking_session_id=reservation.parking_session_id
                AND regexp_replace(upper(session.license_plate_in),'[^A-Z0-9]','','g')=${plate(qaPlate)}
                AND reservation.status='CHECKED_IN' AND reservation.paid_at IS NOT NULL
            RETURNING json_build_object('dayPrice',reservation.day_price,'nightPrice',reservation.night_price,
                'prepaidAmount',reservation.prepaid_amount)::text;""")
        Support.check(result, 'Expected a paid and checked-in reservation created by this QA case.')
        return Support.parse(result)
    }

    static void ageQaVisitForPrepayment(Map visit) {
        String result = apply("""UPDATE parking.parking_sessions
            SET check_in_time=now()-interval '25 hours'
            WHERE parking_session_id=${uuid(visit.id)} AND card_id=${uuid(visit.card.cardId)}
                AND parking_lot_id=${uuid(visit.lot)} AND status='OPEN'
                AND regexp_replace(upper(license_plate_in),'[^A-Z0-9]','','g')=${plate(visit.plate)}
            RETURNING parking_session_id;""")
        Support.check(result == visit.id,'Only the open session and card created by this QA case can be aged.')
    }

    static Map readQaOcrCheckIn(String sessionId,String testPlate,String lotId,String cardId) {
        String result=apply("""SELECT json_build_object('count',COUNT(*),'actor',MIN(e.actor_account_id::text),
            'eventTime',MIN(e.event_time),'note',MIN(e.note),
            'allImages',bool_and(e.license_plate_image_path IS NOT NULL AND e.vehicle_image_path IS NOT NULL
                AND e.person_image_path IS NOT NULL))::text
            FROM parking.parking_events e JOIN parking.parking_sessions s USING(parking_session_id)
            JOIN parking.parking_lots l ON l.parking_lot_id=s.parking_lot_id
            WHERE s.parking_session_id=${uuid(sessionId)} AND s.parking_lot_id=${uuid(lotId)}
                AND s.card_id=${uuid(cardId)} AND s.license_plate_in=${plate(testPlate)}
                AND l.name LIKE 'QA Automation QA%' AND e.event_type='CHECK_IN';""")
        return Support.parse(result)
    }


    static void releaseClosedQaShiftWindow(String shiftId,String lotId) {
        apply("""UPDATE operations.shifts s
            SET end_time=GREATEST(s.start_time + interval '1 second',s.closed_at)
            FROM parking.parking_lots l
            WHERE s.shift_id=${uuid(shiftId)} AND s.parking_lot_id=${uuid(lotId)}
                AND l.parking_lot_id=s.parking_lot_id AND l.name LIKE 'QA Automation QA%'
                AND s.name LIKE 'Ca QA QA%' AND s.status='CLOSED' AND s.closed_at IS NOT NULL
                AND s.end_time>GREATEST(s.start_time + interval '1 second',s.closed_at);""")
    }

}

package qa

class AcceptancePriceRevision {
    static final String RULES = '/catalog/price-rules'
    static final String REVISIONS = '/catalog/revisions/PRICE_RULE'

    static Map prepare(Fixtures fixtures) {
        LocalAcceptanceDb.requireLocal()
        Map lot = fixtures.newLot()
        Map seed = Support.list('partner_admin',RULES).find { it.lifecycleStatus == 'ACTIVE' }
        if (!seed?.pricePlanId || !seed.vehicleTypeId || !seed.ticketTypeId) {
            throw new PreconditionMissing('Cần quy tắc giá đang áp dụng để lấy kiểu giá cho bãi QA.')
        }
        String name = 'QA Bang Gia ' + Support.unique()
        Map draft = UseCaseScenarios.expect('partner_admin','POST',RULES,
            [parkingLotId:lot.id,pricePlanId:seed.pricePlanId,vehicleTypeId:seed.vehicleTypeId,ticketTypeId:seed.ticketTypeId,
             ruleName:name,timeFrom:seed.timeFrom,timeTo:seed.timeTo,basePrice:12345,unit:seed.unit,lostCardFee:0,priority:0],201)
        fixtures.track('rule',draft.priceRuleId)
        Map active = UseCaseScenarios.expect('partner_admin','PATCH',RULES + '/' + draft.priceRuleId + '/activate')
        Support.check(active.lifecycleStatus == 'ACTIVE','Quy tắc nguồn QA chưa hoạt động.')
        Map revision = UseCaseScenarios.expect('partner_admin','POST',REVISIONS,[sourceId:active.priceRuleId,parkingLotId:lot.id])
        return [lot:lot, name:name, path:REVISIONS + '/' + revision.revisionId, revision:revision, rule:active.priceRuleId]
    }

    static void cleanup(Fixtures fixtures, Map created) {
        if (!created) return
        Map revision = UseCaseScenarios.expect('partner_admin','GET',created.path)
        if (revision.state in ['DRAFT','PENDING']) {
            UseCaseScenarios.expect('partner_admin','POST',created.path + '/cancel?parkingLotId=' + created.lot.id,
                [expectedRevision:revision.revision,note:'QA cleanup'])
        }
        if (revision.publishedId && revision.publishedId != created.rule) {
            fixtures.track('rule',revision.publishedId)
        }
    }

}

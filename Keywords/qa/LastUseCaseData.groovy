package qa
class LastUseCaseData {
    static Map cardType(String code='VISITOR') {
        Map row=(Map)Support.list('partner_admin','/catalog/card-types').find { it.code==code }
        if(!row) throw new PreconditionMissing('No '+code+' card type is configured.')
        row
    }
    static Map category(String role='customer') {
        String path=role=='anonymous' ? '/public/support/categories' : '/operations/support-ticket-categories/available'
        Map row=(Map)Support.list(role,path).find { it.categoryId }
        if(!row) throw new PreconditionMissing('No support category is available for the requester role '+role+'.')
        row
    }
    static Map ownCustomer() {
        Map row=(Map)Support.list('system_admin','/people/customers').find { it.accountEmail==Support.account('customer').username }
        if(!row) throw new PreconditionMissing('The supplied customer has no business profile.')
        row
    }
    static Map foreignCustomer() {
        Map row=(Map)Support.list('partner_admin','/people/customers').find { it.accountEmail!=Support.account('customer').username }
        if(!row) throw new PreconditionMissing('No other scoped customer exists for isolated invoice IDOR data.')
        row
    }
    static Map suppliers(Map context) {
        [cardType:{cardType().cardTypeId},registeredCardType:{cardType('REGISTERED').cardTypeId},
            supportCategory:{category().categoryId},ownCustomer:{ownCustomer().customerId},
            foreignCustomer:{foreignCustomer().customerId}]
    }
}

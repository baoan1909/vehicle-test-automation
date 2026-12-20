package qa

/** Verifies email only for a disposable partner created by this test run on local. */
class AcceptancePartnerData {
    static String verifiedToken(Map registration) {
        File envFile = new File((Support.config().qaBackendEnvFile ?: '') as String)
        if (!envFile.isFile()) {
            throw new PreconditionMissing('Set qaBackendEnvFile in .local/config.json for local QA identity setup.')
        }
        URI api = URI.create(Support.api())
        URI authority = URI.create(Support.authority())
        Support.check(api.host in ['localhost', '127.0.0.1'] && authority.host in ['localhost', '127.0.0.1'],
            'Disposable partner identities require local API and identity services.')
        Map payload = registration.payload
        String email = payload.email
        Support.check(email ==~ /qa[a-z0-9_]+@example\.invalid/, 'The applicant must have a generated QA identity.')
        String accountId = UUID.fromString(registration.data.accountId as String).toString()
        Map account = (Map)Support.expect(Support.api('system_admin', 'GET', '/iam/accounts/provisioned/' + accountId),
            200, 'Read the newly created QA applicant')
        String userId = UUID.fromString(account.account.keycloakUserId as String).toString()
        Support.check(account.account.email == email, 'The application account must belong to the generated QA applicant.')

        Map settings = [:]
        envFile.eachLine('UTF-8') { String line ->
            int separator = line.indexOf('=')
            if (separator > 0 && !line.trim().startsWith('#')) {
                settings[line.substring(0, separator).trim()] = line.substring(separator + 1).trim().replaceAll(/^['"]|['"]$/, '')
            }
        }
        Support.check(settings.KEYCLOAK_ADMIN_CLIENT_ID && settings.KEYCLOAK_ADMIN_CLIENT_SECRET,
            'Local identity bootstrap requires the configured service client.')
        Map auth = Support.http('POST', authority.toString() + '/protocol/openid-connect/token',
            Support.query([grant_type: 'client_credentials', client_id: settings.KEYCLOAK_ADMIN_CLIENT_ID,
                client_secret: settings.KEYCLOAK_ADMIN_CLIENT_SECRET]), ['Content-Type':'application/x-www-form-urlencoded'])
        Support.check(auth.status == 200, 'Local identity service client authentication failed.')
        Map headers = ['Authorization': 'Bearer ' + Support.parse(auth.raw as String).access_token,
            'Content-Type': 'application/json']
        String uri = "${authority.scheme}://${authority.authority}/admin${authority.path}/users/${userId}"
        Map identity = Support.http('GET', uri, null, headers)
        Support.check(identity.status == 200 && Support.parse(identity.raw as String).email == email,
            'The identity record must belong to the generated QA applicant.')
        Support.check(Support.http('PUT', uri, Support.JSON.toJson([emailVerified:true, requiredActions:[]]),
            headers).status == 204, 'The local QA applicant email could not be marked verified.')
        NativeContext.protect(payload.password)
        NativeContext.protect(email)
        String token = Authentication.authorize([username: email, password: payload.password]).access_token
        NativeContext.protect(token)
        token
    }
}

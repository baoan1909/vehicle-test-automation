package qa

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import org.jsoup.Jsoup

class Authentication {
    static String random() {
        byte[] data = new byte[48]
        new SecureRandom().nextBytes(data)
        Base64.urlEncoder.withoutPadding().encodeToString(data)
    }
    static String token(String role) {
        Map cached = Support.TOKEN_CACHE[role]
        if (cached && (cached.expiresAt as long) > Instant.now().epochSecond + 30) return cached.accessToken
        Map account = Support.account(role)
        Map result = authorize(account)
        Support.TOKEN_CACHE[role] = [accessToken:result.access_token,
            expiresAt:Instant.now().epochSecond + (result.expires_in as long)]
        result.access_token
    }
    static Map authorize(Map account) {
        String authority = Support.authority()
        String redirect = Support.web()+'/login'
        String verifier = random()
        String state = random()
        String challenge = Base64.urlEncoder.withoutPadding().encodeToString(MessageDigest.getInstance('SHA-256').digest(verifier.getBytes(StandardCharsets.US_ASCII)))
        Map params = [client_id:Support.clientId(),redirect_uri:redirect,response_type:'code',
            scope:'openid profile email roles',state:state,nonce:random(),prompt:'login',
            code_challenge_method:'S256',code_challenge:challenge]
        String address = authority+'/protocol/openid-connect/auth?'+Support.query(params)
        Map first = Support.http('GET',address)
        Support.check(first.status == 200, 'OIDC authorization page could not be loaded.')
        def document = Jsoup.parse(first.raw as String)
        def form = document.selectFirst('form#kc-form-login')
        Support.check(form != null, 'OIDC login form not found; verify Keycloak readiness.')
        URI destination = URI.create(form.attr('action'))
        URI expected = URI.create(authority)
        Support.check(destination.scheme == expected.scheme && destination.host == expected.host && destination.port == expected.port,
            'Refusing to send credentials to an unexpected authentication origin.')
        // Explicit same-origin cookies preserve browser localhost Secure-cookie behavior on local HTTP.
        // Credentials are sent only to the configured Keycloak origin, never to the application API.
        String cookies = (first.headers['set-cookie'] ?: []).collect { it.split(';',2)[0] }.join('; ')
        Map payload = [:]
        form.select('input[type=hidden][name]').each { payload[it.attr('name')] = it.attr('value') }
        payload.username = account.username
        payload.password = account.password
        payload.credentialId = ''
        Map submitted = Support.http('POST',destination.toString(),Support.query(payload),[
            'Content-Type':'application/x-www-form-urlencoded','Cookie':cookies,
            'Origin':"${expected.scheme}://${expected.authority}", 'Referer':address])
        Support.check(submitted.status in [302,303], 'OIDC rejected login or requires an additional account action.')
        String location = submitted.headers.location?.find()
        Support.check(location?.startsWith(redirect+'?'), 'Unexpected OIDC redirect; login did not complete.')
        Map callback = URI.create(location).rawQuery.split('&').collectEntries { pair ->
            String[] parts = pair.split('=',2)
            [URLDecoder.decode(parts[0],StandardCharsets.UTF_8),URLDecoder.decode(parts.length>1 ? parts[1] : '',StandardCharsets.UTF_8)]
        }
        Support.check(callback.state == state && callback.code, 'OIDC callback state or code is invalid.')
        Map exchanged = Support.http('POST',authority+'/protocol/openid-connect/token',Support.query([
            grant_type:'authorization_code',client_id:Support.clientId(),redirect_uri:redirect,
            code:callback.code,code_verifier:verifier]),['Content-Type':'application/x-www-form-urlencoded'])
        Support.check(exchanged.status == 200, 'OIDC PKCE token exchange failed.')
        Map token = Support.parse(exchanged.raw as String)
        Support.check(token.access_token && token.expires_in, 'OIDC response is missing an access token or expiry.')
        token
    }
}

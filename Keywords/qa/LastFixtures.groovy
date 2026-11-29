package qa
/** Tracks final-ten resource IDs only; no credentials/capability tokens enter execution reports. */
class LastFixtures extends Fixtures {
    @Override
    void close() {
        List<Map> owned=resources.findAll { it.type.toString().startsWith('last:') }
        owned.reverseEach { resource ->
            try { LastUseCaseScenarios.cleanup(resource) }
            catch(Throwable failure) { cleanupFailures.add(resource.type+': '+Support.redact(failure.message ?: failure.class.simpleName)) }
        }
        resources.removeAll(owned)
        try { super.close() } finally { resources.addAll(owned) }
    }
}

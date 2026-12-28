package vip.blackchapel.evenly.data

/** Public values that differ per environment. Blank in a build made without them. */
data class BackendConfig(
    val supabaseUrl: String,
    val publishableKey: String,
    val googleWebClientId: String,
) {
    val hasServer: Boolean get() = supabaseUrl.isNotBlank() && publishableKey.isNotBlank()
}

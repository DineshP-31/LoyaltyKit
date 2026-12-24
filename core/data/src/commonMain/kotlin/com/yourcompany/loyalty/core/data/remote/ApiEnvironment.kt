package com.yourcompany.loyalty.core.data.remote

/**
 * The backend each build type talks to. Debug builds use [Debug], release builds use [Prod].
 *
 * TODO: replace the placeholder URLs. `.example` is a reserved domain that never resolves, so
 *  credentials can't reach a stranger's server by accident. Keep the trailing slash.
 *
 * @property useMockApi answer auth calls in the app with [MockAuthApi] instead of calling [baseUrl].
 */
enum class ApiEnvironment(val baseUrl: String, val useMockApi: Boolean) {
    // Set useMockApi to false once the debug server is running.
    Debug(baseUrl = "https://api-debug.loyaltykit.example/v1/", useMockApi = true),
    Prod(baseUrl = "https://api.loyaltykit.example/v1/", useMockApi = false),
}

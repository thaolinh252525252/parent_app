package com.example.parentapp.data

class Repo(private val api: ApiService = Api.svc) {
    suspend fun list(app: String? = null, q: String? = null, skip: Int = 0, take: Int = 50)
            = api.list(app = app, q = q, skip = skip, take = take)
}

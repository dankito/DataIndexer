package net.dankito.data.ui.api

import io.quarkus.test.junit.QuarkusTest
import io.restassured.RestAssured
import org.hamcrest.CoreMatchers
import org.junit.jupiter.api.Test

@QuarkusTest
class DataIndexerResourceTest {

    @Test
    fun testVersionEndpoint() {
        RestAssured.given()
            .`when`().get("/data-indexer/api/v1/version")
            .then()
            .statusCode(200)
            .body(CoreMatchers.`is`("1.0.0"))
    }

}
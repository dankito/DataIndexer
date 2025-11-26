import {ClientErrorResponse} from "./ClientErrorResponse"

export class HttpClientError extends Error {
  
  constructor(readonly response: ClientErrorResponse) {
    super(`${response.statusCode}: ${response.responseBody}`)
    this.name = "HttpClientError"
  }

}
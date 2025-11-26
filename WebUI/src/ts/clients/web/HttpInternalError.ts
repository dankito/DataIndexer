import {InternalErrorResponse} from "./InternalErrorResponse"

export class HttpInternalError extends Error {

  constructor(readonly response: InternalErrorResponse) {
    super(response.message)
    this.name = "HttpInternalError"
  }

}
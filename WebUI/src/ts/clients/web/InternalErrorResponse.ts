import {SerializableThrowable} from "./SerializableThrowable"

export class InternalErrorResponse {

  constructor(readonly message: string, readonly exception: SerializableThrowable | null = null) { }

}
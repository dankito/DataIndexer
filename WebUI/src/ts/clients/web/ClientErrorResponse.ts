export class ClientErrorResponse {

  constructor(readonly requestedUrl: string, readonly statusCode: number, readonly responseBody: any | null = null) { }

}
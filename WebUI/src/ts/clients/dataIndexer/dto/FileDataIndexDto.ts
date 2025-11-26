export class FileDataIndexDto {

  constructor(readonly name: string, readonly path: string, readonly excludeDirectories?: string[]) { }

}
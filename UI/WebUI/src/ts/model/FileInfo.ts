export class FileInfo {

  constructor(
    readonly absolutePath: string,
    readonly pathRelativeToBaseFolder: string,

    readonly filename: string,
    readonly fileExtension: string,
    readonly fileSize: number,

    readonly createdAt: Date,
    readonly lastModifiedAt: Date,
    readonly lastAccessedAt?: Date,
  ) { }

  toString(): string {
    return `${this.filename} (${this.pathRelativeToBaseFolder})`
  }


  static fromJsObject(js: FileInfo): FileInfo {
    return new FileInfo(js.absolutePath, js.pathRelativeToBaseFolder,
      js.filename, js.fileExtension, js.fileSize,
      new Date(js.createdAt), new Date(js.lastModifiedAt), js.lastAccessedAt ? new Date(js.lastAccessedAt) : undefined)
  }

}
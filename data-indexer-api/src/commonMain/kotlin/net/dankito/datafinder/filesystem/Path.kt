package net.dankito.datafinder.filesystem


typealias Path = String

val Path.parent: Path
    get() = if (this.indexOf('/') == -1) ""
            else this.substringBeforeLast('/')
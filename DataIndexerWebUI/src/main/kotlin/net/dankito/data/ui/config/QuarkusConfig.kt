package net.dankito.data.ui.config

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection(
    classNames = [
        "org.apache.pdfbox.pdmodel.encryption.StandardSecurityHandler",
        "org.apache.pdfbox.pdmodel.encryption.PublicKeySecurityHandler",
    ]
)
class QuarkusConfig
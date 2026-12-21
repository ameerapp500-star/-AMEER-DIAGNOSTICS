# Knowledge resolver behavior

Reports and diagnostic detail screens should call `DiagnosticKnowledgeResolver.resolve(code, languageTag)`. It prefers the reviewed multilingual generic seed, uses the existing Arabic generic DTC catalog only for Arabic, and otherwise shows an explicit no-reviewed-translation message. It never silently machine-translates or presents an Arabic-only entry as translated OEM knowledge. The source and resolution state are available to the UI for provenance display.

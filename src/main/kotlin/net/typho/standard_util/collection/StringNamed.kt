package net.typho.standard_util.collection

inline fun <reified N : StringNamed> MutableMap<String, N>.register(value: N) {
    put(value.name, value)?.let { old ->
        throw IllegalStateException("${value.name} already registered as $old in ${N::class.java.name} registry")
    }
}

inline fun <reified N : StringNamed> MutableMap<String, N>.register(vararg values: N) {
    values.forEach { register(it) }
}

interface StringNamed {
    val name: String
}
package swot

import java.io.File

/**
 * Access to the domain lists stored in `lib/domains`.
 */
internal object Resources {
    val root = File("lib/domains")

    val tlds: Set<String> by lazy { readRequiredList("/tlds.txt") }
    val stoplist: Set<String> by lazy { readRequiredList("/stoplist.txt") }

    fun readList(resource: String): Set<String>? {
        return root.resolve(resource.removePrefix("/")).takeIf { it.exists() }
            ?.bufferedReader()?.lineSequence()?.toHashSet()
    }

    fun readRequiredList(resource: String): Set<String> {
        return readList(resource) ?: error("Cannot find $resource")
    }

    /**
     * Domain parts of a file inside [root], most significant part first,
     * e.g. `ng/edu/unaab.txt` becomes `[ng, edu, unaab]`.
     */
    fun domainParts(file: File): List<String> {
        return file.toRelativeString(root).replace('\\', '/').removeSuffix(".txt").split('/')
    }
}

/**
 * Domain parts of an email or domain, most significant part first,
 * e.g. `lee@slac.stanford.edu` becomes `[edu, stanford, slac]`.
 */
internal fun domainParts(emailOrDomain: String): List<String> {
    return emailOrDomain.trim().lowercase()
        .substringAfter('@')
        .substringAfter("://")
        .substringBefore(':')
        .split('.')
        .reversed()
}

/**
 * Checks whether any domain formed by the leading [parts] belongs to [set].
 */
internal fun checkSet(set: Set<String>, parts: List<String>): Boolean {
    val subj = StringBuilder()
    for (part in parts) {
        subj.insert(0, part)
        if (set.contains(subj.toString())) return true
        subj.insert(0, '.')
    }
    return false
}

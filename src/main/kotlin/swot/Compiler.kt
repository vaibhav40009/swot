package swot

import java.io.File

/**
 * @author max
 */

object CompilationState {
    val stoplist = Resources.stoplist.toHashSet()
    val domains = Resources.tlds.toHashSet()
}

fun main() {
    Resources.root.walkTopDown().toList().forEach {
        if (it.isFile) {
            val parts = Resources.domainParts(it)
            if (!checkSet(CompilationState.stoplist, parts) && !checkSet(CompilationState.domains, parts)) {
                CompilationState.domains.add(parts.reversed().joinToString("."))
            }
        }
    }

    val stoplist = CompilationState.stoplist.map { "-$it" }.sorted().joinToString("\n")
    File("out/artifacts").mkdirs()
    File("out/artifacts/swot.txt").writeText(stoplist + "\n" + CompilationState.domains.sorted().joinToString("\n"))
}

package com.mognatez.mcmodmaker.generator

import android.content.Context
import com.mognatez.mcmodmaker.model.ModSpec
import com.mognatez.mcmodmaker.model.ModType
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class GeneratedAddon(val file: File, val summary: List<String>)

object AddonGenerator {

    fun generate(context: Context, spec: ModSpec): GeneratedAddon {
        val workDir = File(context.cacheDir, "addons")
        workDir.deleteRecursively()
        workDir.mkdirs()

        val bpHeader = UUID.randomUUID().toString()
        val bpModule = UUID.randomUUID().toString()
        val rpHeader = UUID.randomUUID().toString()
        val rpModule = UUID.randomUUID().toString()

        val bpName = "BP_${spec.id}"
        val rpName = "RP_${spec.id}"
        val bpDir = File(workDir, bpName).apply { mkdirs() }
        val rpDir = File(workDir, rpName).apply { mkdirs() }

        val description = spec.description.ifBlank { "Add-on generato con MC Mod Maker" }
        val summary = mutableListOf<String>()

        writeJson(File(bpDir, "manifest.json"), Templates.behaviorManifest("[$bpName] ${spec.displayName}", description, bpHeader, bpModule, rpHeader))
        writeJson(File(rpDir, "manifest.json"), Templates.resourceManifest("[$rpName] ${spec.displayName}", description, rpHeader, rpModule, bpHeader))
        writeBytes(File(bpDir, "pack_icon.png"), Textures.packIcon(spec))
        writeBytes(File(rpDir, "pack_icon.png"), Textures.packIcon(spec))

        val rpTexts = File(rpDir, "texts").apply { mkdirs() }
        writeJson(File(rpTexts, "languages.json"), JSONArray(listOf("en_US", "it_IT")))
        File(rpTexts, "it_IT.lang").writeText(Templates.langFile(spec))
        File(rpTexts, "en_US.lang").writeText(Templates.langFile(spec))
        summary.add("Behavior pack + Resource pack")

        when (spec.type) {
            ModType.WEAPON -> {
                writeJson(File(File(bpDir, "items").apply { mkdirs() }, "${spec.id}.json"), Templates.itemJson(spec))
                writeBytes(File(File(rpDir, "textures/items").apply { mkdirs() }, "${spec.id}.png"), Textures.itemTexture(spec))
                writeJson(File(rpDir, "textures/item_texture.json"), Templates.itemTextureJson(spec))
                writeJson(File(File(bpDir, "recipes").apply { mkdirs() }, "${spec.id}_recipe.json"), Templates.weaponRecipeJson(spec))
                summary.add("Arma: ${spec.displayName} (danno ${spec.power})")
                summary.add("Ricetta: 2 diamanti + 1 bastone")
            }
            ModType.BLOCK -> {
                writeJson(File(File(bpDir, "blocks").apply { mkdirs() }, "${spec.id}.json"), Templates.blockJson(spec))
                writeBytes(File(File(rpDir, "textures/blocks").apply { mkdirs() }, "${spec.id}.png"), Textures.blockTexture(spec))
                writeJson(File(rpDir, "textures/terrain_texture.json"), Templates.terrainTextureJson(spec))
                writeJson(File(File(bpDir, "recipes").apply { mkdirs() }, "${spec.id}_recipe.json"), Templates.blockRecipeJson(spec))
                summary.add("Blocco: ${spec.displayName} (durezza ${spec.power}s)")
                summary.add("Ricetta: 4 pietre")
            }
            ModType.MOB -> {
                writeJson(File(File(bpDir, "entities").apply { mkdirs() }, "${spec.id}.json"), Templates.behaviorEntityJson(spec))
                writeJson(File(File(rpDir, "entity").apply { mkdirs() }, "${spec.id}.entity.json"), Templates.clientEntityJson(spec))
                summary.add("Mob: ${spec.displayName} (salute ${spec.power})")
                summary.add(if (spec.hostile) "Comportamento: aggressivo" else "Comportamento: passivo")
            }
            ModType.FOOD -> {
                writeJson(File(File(bpDir, "items").apply { mkdirs() }, "${spec.id}.json"), Templates.itemJson(spec))
                writeBytes(File(File(rpDir, "textures/items").apply { mkdirs() }, "${spec.id}.png"), Textures.itemTexture(spec))
                writeJson(File(rpDir, "textures/item_texture.json"), Templates.itemTextureJson(spec))
                writeJson(File(File(bpDir, "recipes").apply { mkdirs() }, "${spec.id}_recipe.json"), Templates.foodRecipeJson(spec))
                summary.add("Cibo: ${spec.displayName} (nutrimento ${spec.power})")
                summary.add("Effetto: rigenerazione")
                summary.add("Ricetta: mela + lingotto d'oro + zucchero")
            }
        }

        val outFile = File(workDir, "${spec.id}.mcaddon")
        ZipOutputStream(FileOutputStream(outFile)).use { zos ->
            for (dir in listOf(bpDir, rpDir)) {
                dir.walkTopDown()
                    .filter { it.isFile }
                    .sortedBy { it.relativeTo(workDir).invariantSeparatorsPath }
                    .forEach { file ->
                        zos.putNextEntry(ZipEntry(file.relativeTo(workDir).invariantSeparatorsPath))
                        file.inputStream().use { it.copyTo(zos) }
                        zos.closeEntry()
                    }
            }
        }

        return GeneratedAddon(outFile, summary)
    }

    private fun writeJson(file: File, json: Any) {
        file.parentFile?.mkdirs()
        val text = when (json) {
            is org.json.JSONObject -> json.toString(2)
            is JSONArray -> json.toString(2)
            else -> json.toString()
        }
        file.writeText(text)
    }

    private fun writeBytes(file: File, bytes: ByteArray) {
        file.parentFile?.mkdirs()
        file.writeBytes(bytes)
    }
}

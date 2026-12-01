package com.mognatez.mcmodmaker.generator

import com.mognatez.mcmodmaker.model.ModSpec
import com.mognatez.mcmodmaker.model.ModType
import org.json.JSONArray
import org.json.JSONObject

object Templates {

    const val NAMESPACE = "mcm"
    private val VERSION = listOf(1, 0, 0)
    private val MIN_ENGINE = listOf(1, 20, 0)

    private fun arr(items: Collection<*>): JSONArray = JSONArray(items)

    private fun manifest(
        name: String,
        description: String,
        headerUuid: String,
        moduleUuid: String,
        moduleType: String,
        dependencies: List<String>
    ): JSONObject {
        val header = JSONObject()
            .put("name", name)
            .put("description", description)
            .put("uuid", headerUuid)
            .put("version", arr(VERSION))
            .put("min_engine_version", arr(MIN_ENGINE))
        val module = JSONObject()
            .put("type", moduleType)
            .put("uuid", moduleUuid)
            .put("version", arr(VERSION))
        val manifest = JSONObject()
            .put("format_version", 2)
            .put("header", header)
            .put("modules", arr(listOf(module)))
        if (dependencies.isNotEmpty()) {
            val deps = dependencies.map {
                JSONObject().put("uuid", it).put("version", arr(VERSION))
            }
            manifest.put("dependencies", arr(deps))
        }
        return manifest
    }

    fun behaviorManifest(
        name: String,
        description: String,
        headerUuid: String,
        moduleUuid: String,
        rpHeaderUuid: String
    ): JSONObject = manifest(name, description, headerUuid, moduleUuid, "data", listOf(rpHeaderUuid))

    fun resourceManifest(
        name: String,
        description: String,
        headerUuid: String,
        moduleUuid: String,
        bpHeaderUuid: String
    ): JSONObject = manifest(name, description, headerUuid, moduleUuid, "resources", listOf(bpHeaderUuid))

    fun itemJson(spec: ModSpec): JSONObject {
        val isWeapon = spec.type == ModType.WEAPON
        val description = JSONObject()
            .put("identifier", "${NAMESPACE}:${spec.id}")
            .put(
                "menu_category",
                JSONObject()
                    .put("category", if (isWeapon) "equipment" else "items")
                    .put("group", if (isWeapon) "itemGroup.name.sword" else "itemGroup.name.miscFood")
            )
        val components = JSONObject()
            .put("minecraft:display_name", JSONObject().put("value", spec.displayName))
            .put("minecraft:icon", JSONObject().put("texture", "${spec.id}_item"))
            .put("minecraft:max_stack_size", if (isWeapon) 1 else 16)
        if (isWeapon) {
            components
                .put("minecraft:hand_equipped", true)
                .put("minecraft:damage", spec.power)
                .put(
                    "minecraft:durability",
                    JSONObject().put("max_durability", 800 + spec.power * 40)
                )
                .put(
                    "minecraft:enchantable",
                    JSONObject().put("value", 14).put("slot", "sword")
                )
                .put(
                    "minecraft:repairable",
                    JSONObject().put(
                        "repair_items",
                        arr(
                            listOf(
                                JSONObject()
                                    .put("items", arr(listOf("minecraft:diamond")))
                                    .put("repair_amount", 300)
                            )
                        )
                    )
                )
        } else {
            val effects = JSONArray()
                .put(
                    JSONObject()
                        .put("name", "regeneration")
                        .put("chance", 1.0)
                        .put("duration", 10 + spec.power)
                        .put("amplifier", 1)
                )
            components
                .put(
                    "minecraft:food",
                    JSONObject()
                        .put("nutrition", spec.power)
                        .put("saturation_modifier", "normal")
                        .put("can_always_eat", true)
                        .put("effects", effects)
                )
        }
        return JSONObject()
            .put("format_version", "1.20.30")
            .put("minecraft:item", JSONObject().put("description", description).put("components", components))
    }

    fun blockJson(spec: ModSpec): JSONObject {
        val components = JSONObject()
            .put("minecraft:destructible_by_mining", JSONObject().put("seconds_to_destroy", spec.power.toDouble()))
            .put("minecraft:destructible_by_explosion", JSONObject().put("explosion_resistance", spec.power * 2))
            .put("minecraft:friction", 0.8)
            .put("minecraft:map_color", spec.hexColor)
            .put("minecraft:geometry", "minecraft:geometry.full_block")
            .put(
                "minecraft:material_instances",
                JSONObject().put(
                    "*",
                    JSONObject().put("texture", "${spec.id}_block").put("render_method", "opaque")
                )
            )
        return JSONObject()
            .put("format_version", "1.20.30")
            .put(
                "minecraft:block",
                JSONObject()
                    .put(
                        "description",
                        JSONObject()
                            .put("identifier", "${NAMESPACE}:${spec.id}")
                            .put("menu_category", JSONObject().put("category", "construction"))
                    )
                    .put("components", components)
            )
    }

    fun behaviorEntityJson(spec: ModSpec): JSONObject {
        val components = JSONObject()
            .put("minecraft:type_family", JSONObject().put("family", arr(listOf("mob", NAMESPACE))))
            .put("minecraft:health", JSONObject().put("value", spec.power).put("max", spec.power))
            .put("minecraft:movement", JSONObject().put("value", if (spec.hostile) 0.3 else 0.25))
            .put("minecraft:physics", JSONObject())
            .put("minecraft:collision_box", JSONObject().put("width", 0.6).put("height", 1.8))
            .put("minecraft:navigation.walk", JSONObject().put("can_walk", true))
            .put("minecraft:movement.basic", JSONObject())
            .put("minecraft:jump.static", JSONObject())
            .put("minecraft:pushable", JSONObject().put("is_pushable", true))
            .put("minecraft:behavior.random_stroll", JSONObject().put("priority", 6))
            .put(
                "minecraft:behavior.look_at_player",
                JSONObject().put("priority", 7).put("look_distance", 6.0)
            )
            .put("minecraft:behavior.random_look_around", JSONObject().put("priority", 8))
        if (spec.hostile) {
            components
                .put("minecraft:attack", JSONObject().put("damage", 4 + spec.power / 5))
                .put(
                    "minecraft:behavior.melee_attack",
                    JSONObject().put("priority", 3).put("speed_multiplier", 1.2)
                )
                .put(
                    "minecraft:behavior.nearest_attackable_target",
                    JSONObject()
                        .put("priority", 2)
                        .put("must_see", true)
                        .put("entity_types", JSONObject().put("filters", JSONObject().put("test", "is_family").put("subject", "other").put("value", "player")))
                )
        }
        return JSONObject()
            .put("format_version", "1.21.0")
            .put(
                "minecraft:entity",
                JSONObject()
                    .put(
                        "description",
                        JSONObject()
                            .put("identifier", "${NAMESPACE}:${spec.id}")
                            .put("is_spawnable", true)
                            .put("is_summonable", true)
                            .put("is_experimental", false)
                    )
                    .put("components", components)
            )
    }

    fun clientEntityJson(spec: ModSpec): JSONObject {
        val look = if (spec.hostile) {
            "geometry.zombie" to "textures/entity/zombie/zombie"
        } else {
            "geometry.pig" to "textures/entity/pig/pig"
        }
        return JSONObject()
            .put("format_version", "1.10.0")
            .put(
                "minecraft:client_entity",
                JSONObject().put(
                    "description",
                    JSONObject()
                        .put("identifier", "${NAMESPACE}:${spec.id}")
                        .put("materials", JSONObject().put("default", "entity_alphatest"))
                        .put("textures", JSONObject().put("default", look.second))
                        .put("geometry", JSONObject().put("default", look.first))
                        .put("render_controllers", arr(listOf("controller.render.default")))
                        .put(
                            "spawn_egg",
                            JSONObject()
                                .put("base_color", spec.hexColor)
                                .put("overlay_color", "#222222")
                        )
                )
            )
    }

    fun weaponRecipeJson(spec: ModSpec): JSONObject =
        JSONObject()
            .put("format_version", "1.20.30")
            .put(
                "minecraft:recipe_shaped",
                JSONObject()
                    .put("description", JSONObject().put("identifier", "${NAMESPACE}:${spec.id}_recipe"))
                    .put("tags", arr(listOf("crafting_table")))
                    .put("pattern", arr(listOf("X", "X", "S")))
                    .put(
                        "key",
                        JSONObject()
                            .put("X", JSONObject().put("item", "minecraft:diamond"))
                            .put("S", JSONObject().put("item", "minecraft:stick"))
                    )
                    .put("result", JSONObject().put("item", "${NAMESPACE}:${spec.id}"))
            )

    fun foodRecipeJson(spec: ModSpec): JSONObject =
        JSONObject()
            .put("format_version", "1.20.30")
            .put(
                "minecraft:recipe_shapeless",
                JSONObject()
                    .put("description", JSONObject().put("identifier", "${NAMESPACE}:${spec.id}_recipe"))
                    .put("tags", arr(listOf("crafting_table")))
                    .put(
                        "ingredients",
                        arr(listOf("minecraft:apple", "minecraft:gold_ingot", "minecraft:sugar"))
                    )
                    .put("result", JSONObject().put("item", "${NAMESPACE}:${spec.id}"))
            )

    fun blockRecipeJson(spec: ModSpec): JSONObject =
        JSONObject()
            .put("format_version", "1.20.30")
            .put(
                "minecraft:recipe_shaped",
                JSONObject()
                    .put("description", JSONObject().put("identifier", "${NAMESPACE}:${spec.id}_recipe"))
                    .put("tags", arr(listOf("crafting_table")))
                    .put("pattern", arr(listOf("XX", "XX")))
                    .put("key", JSONObject().put("X", JSONObject().put("item", "minecraft:stone")))
                    .put("result", JSONObject().put("item", "${NAMESPACE}:${spec.id}"))
            )

    fun itemTextureJson(spec: ModSpec): JSONObject =
        JSONObject()
            .put("resource_pack_name", "mcm_pack")
            .put("texture_name", "atlas.items")
            .put("texture_data", JSONObject().put("${spec.id}_item", JSONObject().put("textures", "textures/items/${spec.id}")))

    fun terrainTextureJson(spec: ModSpec): JSONObject =
        JSONObject()
            .put("resource_pack_name", "mcm_pack")
            .put("texture_name", "atlas.terrain")
            .put("padding", 8)
            .put("num_mip_levels", 4)
            .put("texture_data", JSONObject().put("${spec.id}_block", JSONObject().put("textures", "textures/blocks/${spec.id}")))

    fun langFile(spec: ModSpec): String {
        val lines = mutableListOf(
            "item.${NAMESPACE}:${spec.id}.name=${spec.displayName}",
            "tile.${NAMESPACE}:${spec.id}.name=${spec.displayName}",
            "entity.${NAMESPACE}:${spec.id}.name=${spec.displayName}",
            "item.${NAMESPACE}:${spec.id}.spawn_egg.name=Uovo ${spec.displayName}"
        )
        return lines.joinToString("\n") + "\n"
    }
}

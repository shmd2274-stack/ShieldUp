package com.example.shieldup.domain.model

import com.example.shieldup.R

data class Game(
    val image: Int = R.drawable.game_image,
    val name: String,
    var enabled: Boolean = true,
    val level: ClassificationLevel = ClassificationLevel.LOW,
    var isInstalled: Boolean = false,
    val packageName: String = "",
    val permissions: List<PermissionType> = ArrayList()
){
    // معرفة إذا كانت اللعبة مثبتة
    fun checkInstalled(packageManager: android.content.pm.PackageManager): Boolean {
        return try {
            packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: android.content.pm.PackageManager.NameNotFoundException) {
            false
        }
    }
}
val gamesPackages = listOf(
    Game(name = "Call of Duty", packageName = "com.activision.callofduty.shooter"),
    Game(name = "Roblox", packageName = "com.roblox.client"),
    Game(name = "Overwatch", packageName = "com.blizzard.overwatch"), // ⚠️ ممكن مايبقاش متاح موبايل
    Game(name = "Kids Police", packageName = "com.sinyee.babybus.police"),
    Game(name = "Talking Angela 2", packageName = "com.outfit7.mytalkingangela2"),
    Game(name = "PUBG", packageName = "com.tencent.ig"),
    Game(name = "Pokemon Go", packageName = "com.nianticlabs.pokemongo"),
    Game(name = "Mobile Legends", packageName = "com.mobile.legends"),
    Game(name = "We Play", packageName = "com.wejoy.weplay"),
    Game(name = "Genshin Impact", packageName = "com.miHoYo.GenshinImpact"),
    Game(name = "Minecraft", packageName = "com.mojang.minecraftpe"),
    Game(name = "Free Fire", packageName = "com.dts.freefireth"),
    Game(name = "Grand", packageName = "com.rockstargames.gtasa"), // GTA
    Game(name = "FIFA", packageName = "com.ea.gp.fifamobile"),
    Game(name = "Fortnite", packageName = "com.epicgames.fortnite"),
    Game(name = "Among Us", packageName = "com.innersloth.spacemafia")
)
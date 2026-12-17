package com.example.game.data

import com.example.game.model.*

object ShinobiCatalog {

    private fun lt(uz: String, ru: String, en: String) = LocalizedText(uz, ru, en)

    private fun buildSkins(
        charId: String,
        tunic: Long,
        pants: Long,
        accent: Long,
        hair: Long,
        skin: Long,
        eye: Long,
        cloak: Long = 0xFF1A1D2B,
        hasCloakDefault: Boolean = false,
        headband: Long = 0xFF223344
    ): List<SkinDef> = listOf(
        SkinDef(
            id = "${charId}_classic",
            characterId = charId,
            name = lt("Klassik libos", "Классический костюм", "Classic Outfit"),
            unlockCondition = lt("Boshlang‘ich ochiq", "Открыто с начала", "Default Unlocked"),
            costCoins = 0,
            tunicColorHex = tunic,
            pantsColorHex = pants,
            accentColorHex = accent,
            hairColorHex = hair,
            skinColorHex = skin,
            eyeGlowHex = eye,
            cloakColorHex = cloak,
            hasCloak = hasCloakDefault,
            headbandColorHex = headband
        ),
        SkinDef(
            id = "${charId}_battle",
            characterId = charId,
            name = lt("Jangovor zirh", "Боевая броня", "Battle Armor"),
            unlockCondition = lt("Do‘kondan 350 coin", "350 монет в магазине", "350 Coins in Shop"),
            costCoins = 350,
            tunicColorHex = accent,
            pantsColorHex = 0xFF141824,
            accentColorHex = tunic,
            hairColorHex = hair,
            skinColorHex = skin,
            eyeGlowHex = eye,
            cloakColorHex = 0xFF2C1E1A,
            hasCloak = true,
            headbandColorHex = 0xFFB83227
        ),
        SkinDef(
            id = "${charId}_anbu",
            characterId = charId,
            name = lt("Tungi Anbu", "Ночной Анбу", "Shadow Anbu"),
            unlockCondition = lt("Do‘kondan 650 coin", "650 монет в магазине", "650 Coins in Shop"),
            costCoins = 650,
            tunicColorHex = 0xFF1E272E,
            pantsColorHex = 0xFF10151C,
            accentColorHex = 0xFFD2DAE2,
            hairColorHex = hair,
            skinColorHex = skin,
            eyeGlowHex = 0xFFFF3F34,
            cloakColorHex = 0xFF141821,
            hasCloak = true,
            headbandColorHex = 0xFF485460
        ),
        SkinDef(
            id = "${charId}_legend",
            characterId = charId,
            name = lt("Oltin Afsona", "Золотая легенда", "Golden Legend"),
            unlockCondition = lt("Rank 8 yoki 1200 coin", "Ранг 8 или 1200 монет", "Rank 8 or 1200 Coins"),
            costCoins = 1200,
            unlockRankStage = 8,
            tunicColorHex = 0xFFD4AF37,
            pantsColorHex = 0xFF121629,
            accentColorHex = 0xFFFF6B1A,
            hairColorHex = hair,
            skinColorHex = skin,
            eyeGlowHex = 0xFF00E5FF,
            cloakColorHex = 0xFFFAF0CA,
            hasCloak = true,
            headbandColorHex = 0xFFFFB703
        )
    )

    private fun j(
        id: String,
        uz: String, ru: String, en: String,
        descUz: String, descRu: String, descEn: String,
        cost: Float, cd: Float, dmg: Float, lvl: Int,
        type: JutsuType, c1: Long, c2: Long, scale: Float = 1f, ult: Boolean = false
    ) = JutsuDef(
        id = id,
        name = lt(uz, ru, en),
        description = lt(descUz, descRu, descEn),
        chakraCost = cost,
        cooldownSec = cd,
        baseDamage = dmg,
        unlockLevel = lvl,
        type = type,
        primaryColorHex = c1,
        secondaryColorHex = c2,
        effectScale = scale,
        isUltimate = ult
    )

    val allShinobi: List<ShinobiDef> = listOf(
        // --- 7 STARTER APPRENTICE SHINOBI ---
        ShinobiDef(
            id = "naruto",
            name = "Naruto Uzumaki",
            title = lt("To‘q sariq chaqmoq", "Оранжевый ниндзя Конохи", "Number One Unpredictable Shinobi"),
            isStarter = true,
            unlockCoins = 0,
            unlockRankStage = 0,
            baseHp = 1050f, baseChakra = 110f, baseAttack = 64f, baseDefense = 42f, baseSpeed = 6.8f,
            fightingStyle = lt("Klonlar va Rasengan zarbalari", "Клоны и ударный Расенган", "Shadow Clone rush & Rasengan"),
            awakeningName = lt("Kurama Chakra Rejimi", "Режим чакры Курамы", "Nine-Tails Chakra Cloak"),
            awakeningColorHex = 0xFFFFA502,
            auraStyle = AuraStyle.NINE_TAILS_FLAME,
            hairStyle = HairStyle.SPIKY,
            hasHeadband = true,
            voicePitchHz = 235f,
            jutsus = listOf(
                j("naruto_clone", "Soya Klonlari Hujumi", "Атака теневых клонов", "Shadow Clone Barrage",
                    "3 ta soya kloni bilan tezkor hujum", "Стремительная атака 3 теневых клонов", "Rush strike with 3 shadow clones",
                    24f, 4.0f, 115f, 1, JutsuType.CLONE_SWARM, 0xFFFF8C00, 0xFFFFD166, 1.0f),
                j("naruto_rasengan", "Rasengan", "Расенган", "Rasengan",
                    "Aylanuvchi chakra shari bilan kuchli zarba", "Вращающаяся сфера чакры", "Spinning condensed chakra orb dash",
                    34f, 5.5f, 165f, 3, JutsuType.DASH_STRIKE, 0xFF00D4FF, 0xFFE0FFFF, 1.15f),
                j("naruto_odama", "Ulkan Rasengan", "Огромный Расенган", "Giant Rasengan",
                    "Keng maydonli ulkan chakra portlashi", "Мощный взрыв гигантского Расенгана", "Massive high-impact chakra sphere",
                    46f, 7.5f, 225f, 10, JutsuType.AREA_BLAST, 0xFF00A8FF, 0xFFFFFFFF, 1.55f),
                j("naruto_shuriken", "Shamol: Rasenshuriken", "Стихия ветра: Расенсюрикен", "Wind Style: Rasenshuriken",
                    "Uzoq masofaga uchuvchi aylanma shuriken", "Дальнобойный вихревой сюрикен чакры", "Long-range vortex chakra shuriken",
                    55f, 9.0f, 275f, 20, JutsuType.PROJECTILE, 0xFF70E0FF, 0xFFFF9F1C, 1.7f)
            ),
            ultimateJutsu = j("naruto_ult", "Olti Yo‘l: Ulkan Bijuu Rasenshuriken", "Шесть Путей: Биджу Расенсюрикен", "Six Paths: Massive Rasenshuriken",
                "Cinematic osmon zarbasi", "Кинематографичный небесный удар", "Cinematic sky-shattering chakra storm",
                90f, 14f, 440f, 1, JutsuType.BEAM_BARRAGE, 0xFFFFB703, 0xFF00E5FF, 2.3f, ult = true),
            skins = buildSkins("naruto", 0xFFFF6B1A, 0xFF1F2937, 0xFF111827, 0xFFFFD166, 0xFFF5CBA7, 0xFF00D4FF)
        ),

        ShinobiDef(
            id = "sasuke",
            name = "Sasuke Uchiha",
            title = lt("Sharingan Merosxo‘ri", "Наследник Шарингана", "Last Uchiha Prodigy"),
            isStarter = true,
            unlockCoins = 0,
            unlockRankStage = 0,
            baseHp = 980f, baseChakra = 115f, baseAttack = 70f, baseDefense = 39f, baseSpeed = 7.4f,
            fightingStyle = lt("Chidori va Olov Usuli", "Чидори и Техники Огня", "Chidori speed & Fire Style"),
            awakeningName = lt("Mangekyo Susanoo Qalqoni", "Покров Сусаноо", "Mangekyo Susanoo Aura"),
            awakeningColorHex = 0xFF8E44AD,
            auraStyle = AuraStyle.CURSE_SUSANOO,
            hairStyle = HairStyle.DUCKBUTT,
            hasHeadband = true,
            voicePitchHz = 185f,
            jutsus = listOf(
                j("sasuke_fireball", "Olov Sharchasi Jutsusi", "Огненный шар", "Fire Style: Fireball Jutsu",
                    "Katta alangali o‘q otadi", "Выпускает мощный огненный шар", "Blasts a blazing fire sphere",
                    25f, 4.2f, 120f, 1, JutsuType.PROJECTILE, 0xFFFF4500, 0xFFFFD700, 1.1f),
                j("sasuke_chidori", "Chidori", "Чидори", "Chidori",
                    "Yashin tezligidagi chaqmoq zarbasi", "Молниеносный пробивной рывок", "Lightning blade high-speed dash",
                    35f, 5.5f, 175f, 3, JutsuType.DASH_STRIKE, 0xFF00E5FF, 0xFFFFFFFF, 1.2f),
                j("sasuke_nagashi", "Chidori Oqimi", "Поток Чидори", "Chidori Stream",
                    "Atrofdagi raqiblarni chaqmoq bilan uradi", "Разряд молнии вокруг тела", "360-degree lightning shockwave",
                    45f, 7.0f, 220f, 10, JutsuType.AREA_BLAST, 0xFF38BDF8, 0xFF9B59B6, 1.5f),
                j("sasuke_amaterasu", "Amaterasu Qora Alangasi", "Аматерасу", "Amaterasu Black Flame",
                    "So‘nmas qora alanga to‘lqini", "Неугасимое чёрное пламя", "Unquenchable crimson-black inferno",
                    55f, 9.0f, 280f, 20, JutsuType.AREA_BLAST, 0xFF1A001A, 0xFFE63946, 1.75f)
            ),
            ultimateJutsu = j("sasuke_ult", "Indra O‘qi: Susanoo Chaqmog‘i", "Стрела Индры", "Indra's Arrow: Susanoo",
                "Qora binafsha Susanoo yashini", "Удар молнии Сусаноо", "Cinematic Susanoo thunder lance",
                90f, 14f, 455f, 1, JutsuType.BEAM_BARRAGE, 0xFF9B59B6, 0xFF00E5FF, 2.3f, ult = true),
            skins = buildSkins("sasuke", 0xFF2C3E50, 0xFFECF0F1, 0xFF8E44AD, 0xFF141824, 0xFFF5CBA7, 0xFFE63946)
        ),

        ShinobiDef(
            id = "sakura",
            name = "Sakura Haruno",
            title = lt("Konoha Guli", "Ученица Цунаде", "Fist of the Leaf"),
            isStarter = true,
            unlockCoins = 0,
            unlockRankStage = 0,
            baseHp = 1020f, baseChakra = 105f, baseAttack = 72f, baseDefense = 44f, baseSpeed = 6.5f,
            fightingStyle = lt("Yerni yoruvchi og‘ir mushtlar", "Сокрушительные удары чакры", "Earth-shattering chakra fists"),
            awakeningName = lt("Yuz Shifo Muhrlari", "Печать ста исцелений", "Hundred Healings Seal"),
            awakeningColorHex = 0xFFFF6B9D,
            auraStyle = AuraStyle.HUNDRED_HEALINGS,
            hairStyle = HairStyle.SHORT_BOB,
            hasHeadband = true,
            voicePitchHz = 270f,
            jutsus = listOf(
                j("sakura_impact", "Gilos Zarbasi", "Удар сакуры", "Cherry Blossom Impact",
                    "Yerni sindiruvchi kuchli musht", "Мощный удар о землю", "Ground-shattering chakra slam",
                    24f, 4.0f, 130f, 1, JutsuType.AREA_BLAST, 0xFFFF6B9D, 0xFFFFC2D4, 1.25f),
                j("sakura_dash", "Shiddatli Sakrash Zarbasi", "Прыжок разрушения", "Crimson Leap Smash",
                    "Havodan tushib zarba beradi", "Сокрушительный прыжок сверху", "Aerial dive punch shockwave",
                    34f, 5.5f, 175f, 4, JutsuType.DASH_STRIKE, 0xFFFF4D8D, 0xFFFFFFFF, 1.3f),
                j("sakura_heal", "Chakra Tiklanishi", "Медицинская чакра", "Mystical Palm Burst",
                    "HP tiklaydi va raqibni itaradi", "Восстанавливает здоровье и отталкивает врага", "Shockwave pulse & self-heal boost",
                    42f, 8.0f, 145f, 12, JutsuType.DEFENSE_COUNTER, 0xFF2ECC71, 0xFFFF85A1, 1.4f)
            ),
            ultimateJutsu = j("sakura_ult", "Byakugo: Yerni Yemiruvchi Zarba", "Бьякуго: Сокрушение арены", "Byakugo: Hundred Blossom Ruin",
                "Arena yorilib ketadigan halokatli zarba", "Кинематографический сокрушительный удар", "Cinematic crater-splitting megaton slam",
                85f, 14f, 425f, 1, JutsuType.AREA_BLAST, 0xFFFF477E, 0xFFFFB3C6, 2.2f, ult = true),
            skins = buildSkins("sakura", 0xFFE84393, 0xFF2D3436, 0xFFFFFFFF, 0xFFFF9FF3, 0xFFFADBD8, 0xFF2ECC71)
        ),

        ShinobiDef(
            id = "hinata",
            name = "Hinata Hyuga",
            title = lt("Byakugan Malikasi", "Принцесса Бьякугана", "Byakugan Gentle Fist"),
            isStarter = true,
            unlockCoins = 0,
            unlockRankStage = 0,
            baseHp = 990f, baseChakra = 115f, baseAttack = 62f, baseDefense = 46f, baseSpeed = 7.0f,
            fightingStyle = lt("Yumshoq Musht va 64 Zarba", "Мягкий кулак Хьюга", "Gentle Fist & Twin Lion Fists"),
            awakeningName = lt("Egizak Arslon Mushti", "Парные львиные кулаки", "Twin Lion Byakugan"),
            awakeningColorHex = 0xFF9B59B6,
            auraStyle = AuraStyle.BYAKUGAN_LION,
            hairStyle = HairStyle.LONG_STRAIGHT,
            hasHeadband = true,
            voicePitchHz = 285f,
            jutsus = listOf(
                j("hinata_palm", "Havo Kafti", "Вакуумная ладонь", "Eight Trigrams Air Palm",
                    "Chakra to‘lqinini uzoqdan otadi", "Удар сжатым воздухом", "Compressed chakra palm projectile",
                    22f, 3.8f, 118f, 1, JutsuType.PROJECTILE, 0xFFA29BFE, 0xFFFFFFFF, 1.05f),
                j("hinata_kaiten", "Himoya Aylanishi", "Вращение небес", "Protective 64 Palms Spin",
                    "Aylanuvchi chakra qalqoni", "Защитный вихрь чакры", "Spinning chakra dome deflection",
                    32f, 5.5f, 155f, 4, JutsuType.DEFENSE_COUNTER, 0xFF74B9FF, 0xFFE0FFFF, 1.35f),
                j("hinata_lion", "Egizak Arslon Zarbasi", "Львиный натиск", "Twin Lion Step",
                    "Raqib chakrasini kesuvchi hujum", "Серия ударов львиной чакры", "Twin chakra lion rush combo",
                    46f, 7.0f, 220f, 12, JutsuType.DASH_STRIKE, 0xFF6C5CE7, 0xFF00D4FF, 1.5f)
            ),
            ultimateJutsu = j("hinata_ult", "Hakke: Ikki Arslon Bo‘roni", "Хакке: Буря львов", "Eight Trigrams: Twin Lion Burst",
                "Byakugan bilan 64 nuqtali zarba", "64 удара Бьякугана", "Cinematic 64-palm Byakugan finisher",
                85f, 14f, 420f, 1, JutsuType.BEAM_BARRAGE, 0xFF8E44AD, 0xFF74B9FF, 2.2f, ult = true),
            skins = buildSkins("hinata", 0xFFD6CCFF, 0xFF1F2A44, 0xFF483D8B, 0xFF1E2238, 0xFFFADBD8, 0xFFE8DAEF)
        ),

        ShinobiDef(
            id = "kiba",
            name = "Kiba Inuzuka",
            title = lt("Yirtqich Tish", "Звериный клык", "Wild Fang Striker"),
            isStarter = true,
            unlockCoins = 0,
            unlockRankStage = 0,
            baseHp = 1000f, baseChakra = 100f, baseAttack = 65f, baseDefense = 40f, baseSpeed = 7.7f,
            fightingStyle = lt("Tezkor aylanma tish hujumlari", "Вихревые звериные рывки", "High-speed Fang Over Fang"),
            awakeningName = lt("Ikki Boshli Bo‘ri Ruhi", "Двуглавый зверь", "Savage Beast Cloak"),
            awakeningColorHex = 0xFFD35400,
            auraStyle = AuraStyle.BEAST_FANG,
            hairStyle = HairStyle.WILD_MANE,
            hasHeadband = true,
            voicePitchHz = 215f,
            jutsus = listOf(
                j("kiba_fang", "Tish Uzra Tish (Gatsuga)", "Клык сквозь клык", "Fang Over Fang",
                    "Tez aylanuvchi burg‘u zarbasi", "Скоростное вращение-рывок", "High-velocity spinning drill dash",
                    24f, 4.0f, 128f, 1, JutsuType.DASH_STRIKE, 0xFFE67E22, 0xFFFFFFFF, 1.15f),
                j("kiba_claw", "To‘rt Oyoq Hamla", "Звериный натиск", "Four-Legged Rush",
                    "Yirtqich chaqqonligi bilan ketma-ket zarba", "Серия диких ударов", "Rapid feral combo surge",
                    34f, 5.5f, 170f, 5, JutsuType.CLONE_SWARM, 0xFFD35400, 0xFFF39C12, 1.3f),
                j("kiba_howl", "Bo‘ri Bo‘roni", "Звериный вихрь", "Garoga Vortex",
                    "Ulkan aylanuvchi tornado hujumi", "Гигантский звериный вихрь", "Giant spinning beast tornado",
                    48f, 7.5f, 225f, 14, JutsuType.AREA_BLAST, 0xFFC0392B, 0xFFF39C12, 1.5f)
            ),
            ultimateJutsu = j("kiba_ult", "Uch Boshli Bo‘ri Portlashi", "Трёхглавый волчий клык", "Three-Headed Fang Impact",
                "Maydonni yorib o‘tuvchi ulkan aylanma", "Сокрушительный вихрь трёх клыков", "Cinematic mega beast vortex slam",
                85f, 14f, 415f, 1, JutsuType.DASH_STRIKE, 0xFFE67E22, 0xFFFFD166, 2.2f, ult = true),
            skins = buildSkins("kiba", 0xFF546E7A, 0xFF263238, 0xFFE67E22, 0xFF4E342E, 0xFFF5CBA7, 0xFFFF9F1C)
        ),

        ShinobiDef(
            id = "shikamaru",
            name = "Shikamaru Nara",
            title = lt("Soya Strategi", "Гений теней", "Shadow Tactician"),
            isStarter = true,
            unlockCoins = 0,
            unlockRankStage = 0,
            baseHp = 960f, baseChakra = 125f, baseAttack = 60f, baseDefense = 45f, baseSpeed = 6.4f,
            fightingStyle = lt("Soya qopqoni va taktik bomba", "Теневые ловушки и взрывы", "Shadow traps & paper bombs"),
            awakeningName = lt("Cheksiz Soya Maydoni", "Тёмный разум Нара", "Master Strategist Focus"),
            awakeningColorHex = 0xFF4B5563,
            auraStyle = AuraStyle.SHADOW_POSSESSION,
            hairStyle = HairStyle.PONYTAIL,
            hasHeadband = true,
            voicePitchHz = 175f,
            jutsus = listOf(
                j("shika_shadow", "Soya Bog‘lash Jutsusi", "Теневой захват", "Shadow Possession Jutsu",
                    "Yerdan soya cho‘zib raqibni tutadi", "Теневой захват по земле", "Ground shadow snare & strike",
                    24f, 4.5f, 122f, 1, JutsuType.PROJECTILE, 0xFF1F2937, 0xFF6B7280, 1.15f),
                j("shika_bomb", "Portlovchi Muhr Zanjiri", "Взрывная цепь печатей", "Explosive Tag Kunai Trap",
                    "Portlovchi qog‘ozlar yomg‘iri", "Залп взрывных кунаев", "Tactical explosive kunai detonation",
                    34f, 5.5f, 168f, 4, JutsuType.AREA_BLAST, 0xFFFF6B1A, 0xFF1F2937, 1.3f),
                j("shika_strangle", "Soya Nayzalari", "Теневое удушение", "Shadow Sewing Needles",
                    "O‘tkir soya tikanlari zarbasi", "Шипы из тени", "Piercing 3D shadow spikes",
                    46f, 7.2f, 225f, 12, JutsuType.AREA_BLAST, 0xFF111827, 0xFF9CA3AF, 1.55f)
            ),
            ultimateJutsu = j("shika_ult", "Nara Strategiyasi: Qora Choh", "Стратегия Нара: Теневая бездна", "Shadow Abyss Explosion",
                "Soya bilan qamab ulkan portlash uyushtiradi", "Теневой захват и гигантский взрыв", "Cinematic shadow bind & massive blast",
                85f, 14f, 420f, 1, JutsuType.BEAM_BARRAGE, 0xFF111827, 0xFFFF6B1A, 2.2f, ult = true),
            skins = buildSkins("shikamaru", 0xFF2E5A44, 0xFF1B2631, 0xFF5D6D7E, 0xFF17202A, 0xFFF5CBA7, 0xFF9CA3AF)
        ),

        ShinobiDef(
            id = "choji",
            name = "Choji Akimichi",
            title = lt("Tog‘ Qudrati", "Сила великана", "Colossal Butterfly Might"),
            isStarter = true,
            unlockCoins = 0,
            unlockRankStage = 0,
            baseHp = 1220f, baseChakra = 95f, baseAttack = 68f, baseDefense = 54f, baseSpeed = 5.8f,
            fightingStyle = lt("Kattalashish va inson to‘pi", "Расширение и живой шар", "Human Boulder & Giant Slam"),
            awakeningName = lt("Kapalak Chakra Qanotlari", "Крылья бабочки Акимичи", "Butterfly Chakra Wings"),
            awakeningColorHex = 0xFFFF4D9D,
            auraStyle = AuraStyle.BUTTERFLY_CHAKRA,
            hairStyle = HairStyle.SPIKY,
            hasHeadband = true,
            voicePitchHz = 165f,
            jutsus = listOf(
                j("choji_boulder", "Inson Sharchasi (Nikudan)", "Мясной танк", "Human Boulder",
                    "Aylanuvchi og‘ir shar bo‘lib uradi", "Стремительный катящийся шар", "Rolling human boulder slam",
                    25f, 4.2f, 135f, 1, JutsuType.DASH_STRIKE, 0xFFE67E22, 0xFFFFB703, 1.25f),
                j("choji_palm", "Ulkan Kaft Zarbasi", "Удар гигантской ладони", "Multi-Size Palm Smash",
                    "Katta chakra kafti bilan zarba", "Удар огромной ладонью", "Colossal ground shockwave palm",
                    36f, 6.0f, 185f, 5, JutsuType.AREA_BLAST, 0xFFFF6B9D, 0xFFFFB703, 1.45f),
                j("choji_spike", "Tikanli Sharcha", "Шипастый танк", "Spiky Human Boulder",
                    "Himoyani yorib o‘tuvchi kuchli aylanma", "Пробивной шипастый шар", "Armored spiky rush barrage",
                    48f, 7.5f, 235f, 14, JutsuType.DASH_STRIKE, 0xFFD35400, 0xFFFF4D9D, 1.6f)
            ),
            ultimateJutsu = j("choji_ult", "Kapalak Qanoti: Osmon Zarbasi", "Крылья бабочки: Сокрушение", "Butterfly Bullet Bomb",
                "Pushti chakra qanotlari bilan yerga urish", "Удар крыльев бабочки", "Cinematic butterfly chakra megabomb",
                85f, 14f, 435f, 1, JutsuType.AREA_BLAST, 0xFFFF4D9D, 0xFFFFD166, 2.3f, ult = true),
            skins = buildSkins("choji", 0xFFC0392B, 0xFF2C3E50, 0xFFF39C12, 0xFF6E2C00, 0xFFF5CBA7, 0xFFFF4D9D)
        ),

        // --- 17 UNLOCKABLE LEGENDARY SHINOBI (TOTAL 24) ---
        ShinobiDef(
            id = "kakashi",
            name = "Kakashi Hatake",
            title = lt("Nusxalovchi Ninja", "Копирующий ниндзя", "Copy Ninja of the Sharingan"),
            isStarter = false, unlockCoins = 700, unlockRankStage = 6,
            baseHp = 1040f, baseChakra = 120f, baseAttack = 72f, baseDefense = 46f, baseSpeed = 7.4f,
            fightingStyle = lt("Raikiri va Kamui texnikalari", "Райкири и Камуи", "Raikiri precision & Kamui"),
            awakeningName = lt("Ikki Mangekyo Kamui", "Двойной Мангекьо Камуи", "Double Sharingan Awakening"),
            awakeningColorHex = 0xFF00D4FF, auraStyle = AuraStyle.LIGHTNING_BLADE, hairStyle = HairStyle.MASKED_SPIKY, hasHeadband = true, voicePitchHz = 160f,
            jutsus = listOf(
                j("kakashi_dog", "Chaqmoq Bo‘risi", "Молниеносный пёс", "Lightning Beast Tracking Fang", "Chaqmoq to‘lqini yuboradi", "Волна молнии", "Lightning hound projectile", 25f, 4f, 130f, 1, JutsuType.PROJECTILE, 0xFF00D4FF, 0xFFFFFFFF, 1.15f),
                j("kakashi_raikiri", "Raikiri (Chaqmoq Kesari)", "Райкири", "Lightning Blade: Raikiri", "Teshuvchi chaqmoq zarbasi", "Молниеносный клинок", "Piercing Raikiri dash", 36f, 5.5f, 185f, 5, JutsuType.DASH_STRIKE, 0xFF38BDF8, 0xFFFFFFFF, 1.3f),
                j("kakashi_kamui", "Kamui Bo‘shliq Girdobi", "Вихрь Камуи", "Kamui Space Warp", "O‘lchovlararo portlash", "Пространственный разлом", "Dimensional vortex implosion", 50f, 8f, 245f, 15, JutsuType.AREA_BLAST, 0xFFE63946, 0xFF1F2937, 1.6f)
            ),
            ultimateJutsu = j("kakashi_ult", "Kamui Raikiri: Susanoo Qanoti", "Камуи Райкири", "Susanoo: Kamui Lightning", "Zangori Susanoo zarbasi", "Удар Сусаноо Камуи", "Cinematic Kamui Lightning strike", 90f, 14f, 460f, 1, JutsuType.BEAM_BARRAGE, 0xFF00D4FF, 0xFFE63946, 2.3f, ult = true),
            skins = buildSkins("kakashi", 0xFF2D5A3C, 0xFF1A252F, 0xFF34495E, 0xFFCFD8DC, 0xFFF5CBA7, 0xFFE63946)
        ),

        ShinobiDef(
            id = "itachi",
            name = "Itachi Uchiha",
            title = lt("Qarg‘alar Illyuziyasi", "Гений иллюзий Учиха", "Master of Tsukuyomi"),
            isStarter = false, unlockCoins = 950, unlockRankStage = 9,
            baseHp = 1020f, baseChakra = 130f, baseAttack = 76f, baseDefense = 44f, baseSpeed = 7.6f,
            fightingStyle = lt("Qarg‘a klonlari va Amaterasu", "Вороны, Цукуёми и Аматерасу", "Crow clones & Mangekyo flames"),
            awakeningName = lt("Totsuka Qilichi Susanoo", "Сусаноо Итачи", "Crimson Susanoo"),
            awakeningColorHex = 0xFFE63946, auraStyle = AuraStyle.MANGEKYO_CRIMSON, hairStyle = HairStyle.PONYTAIL, hasHeadband = true, voicePitchHz = 152f,
            jutsus = listOf(
                j("itachi_crow", "Qarg‘alar To‘dasi Genjutsu", "Клоны из ворон", "Crow Clone Mirage", "Qora patlar va tezkor zarba", "Рывок с воронами", "Shadow crow swarm blitz", 26f, 4.2f, 132f, 1, JutsuType.CLONE_SWARM, 0xFF111827, 0xFFE63946, 1.2f),
                j("itachi_fire", "Olov Usuli: Feniks Guli", "Цветы феникса", "Phoenix Flower Scarlet Claw", "Olovli shurikenlar yomg‘iri", "Огненные сюрикены", "Multi-fireball shuriken volley", 36f, 5.5f, 180f, 5, JutsuType.PROJECTILE, 0xFFFF4500, 0xFFFFB703, 1.3f),
                j("itachi_amaterasu", "Amaterasu Qo‘ng‘irog‘i", "Чёрное пламя Аматерасу", "Amaterasu Ignition", "Qizil-qora halokatli alanga", "Вспышка чёрного пламени", "Instant black flame eruption", 50f, 7.8f, 245f, 15, JutsuType.AREA_BLAST, 0xFF1F0A1D, 0xFFE63946, 1.6f)
            ),
            ultimateJutsu = j("itachi_ult", "Tsukuyomi va Totsuka Zarbasi", "Цукуёми и Меч Тоцука", "Tsukuyomi: Totsuka Seal", "Qizil oy ostida muhrlovchi zarba", "Запечатывающий удар Сусаноо", "Cinematic red moon Susanoo seal", 90f, 14f, 470f, 1, JutsuType.BEAM_BARRAGE, 0xFFE63946, 0xFFFF6B1A, 2.4f, ult = true),
            skins = buildSkins("itachi", 0xFF11151C, 0xFF141824, 0xFFC0392B, 0xFF111118, 0xFFF5CBA7, 0xFFE63946, cloak = 0xFF11151C, hasCloakDefault = true)
        ),

        ShinobiDef(
            id = "madara",
            name = "Madara Uchiha",
            title = lt("Uchiha Afsonasi", "Легенда клана Учиха", "Ghost of the Uchiha"),
            isStarter = false, unlockCoins = 1600, unlockRankStage = 13,
            baseHp = 1200f, baseChakra = 140f, baseAttack = 84f, baseDefense = 52f, baseSpeed = 7.3f,
            fightingStyle = lt("Ulkan Olov va Meteorit", "Огненное уничтожение и Метеор", "Majestic Destroyer & Perfect Susanoo"),
            awakeningName = lt("Olti Yo‘l Madara", "Мадара Шести Путей", "Six Paths Rinnegan"),
            awakeningColorHex = 0xFF6C5CE7, auraStyle = AuraStyle.PERFECT_SUSANOO, hairStyle = HairStyle.WILD_MANE, hasHeadband = false, voicePitchHz = 135f,
            jutsus = listOf(
                j("madara_fire", "Ulkan Olov Vayronasi", "Великое огненное уничтожение", "Majestic Destroyer Flame", "Keng olov to‘lqini", "Стена огня", "Massive sea of crimson flames", 28f, 4.5f, 150f, 1, JutsuType.PROJECTILE, 0xFFFF3F00, 0xFFFFB703, 1.45f),
                j("madara_limbo", "Limbo Ko‘rinmas Zarbasi", "Невидимые тени Лимбо", "Limbo Border Jail", "Ko‘rinmas zarba to‘lqini", "Ударная волна Лимбо", "Rinnegan shockwave ring", 40f, 6.0f, 205f, 6, JutsuType.AREA_BLAST, 0xFF8E44AD, 0xFF00E5FF, 1.5f),
                j("madara_susanoo", "Susanoo Qilich Kesishi", "Клинок Сусаноо", "Susanoo Twin Cleave", "Moviy chakra qilich zarbasi", "Рассечение клинком Сусаноо", "Colossal blue Susanoo slash", 52f, 8.0f, 265f, 16, JutsuType.DASH_STRIKE, 0xFF00A8FF, 0xFF6C5CE7, 1.75f)
            ),
            ultimateJutsu = j("madara_ult", "Tengai Shinsei: Ikki Meteorit", "Тенгай Шинсей: Метеорит", "Shattered Heaven: Twin Meteors", "Osmondan ulkan meteorit tushiradi", "Падение гигантского метеорита", "Cinematic twin meteor devastation", 95f, 15f, 510f, 1, JutsuType.AREA_BLAST, 0xFF8E44AD, 0xFFFF4500, 2.6f, ult = true),
            skins = buildSkins("madara", 0xFF8B1E24, 0xFF1A1A2E, 0xFF2C3E50, 0xFF111118, 0xFFF5CBA7, 0xFF9B59B6, cloak = 0xFF8B1E24, hasCloakDefault = true)
        ),

        ShinobiDef(
            id = "obito",
            name = "Obito Uchiha",
            title = lt("Maskali Soya", "Шиноби в маске", "Phantom of Kamui"),
            isStarter = false, unlockCoins = 1200, unlockRankStage = 10,
            baseHp = 1100f, baseChakra = 125f, baseAttack = 78f, baseDefense = 48f, baseSpeed = 7.3f,
            fightingStyle = lt("Kamui Girdobi va Olov Raqsi", "Камуи и Вихрь пламени", "Kamui phase & Bomb Blast Dance"),
            awakeningName = lt("O‘n Dumli Jinchuriki", "Джинчурики Десятихвостого", "Ten-Tails Sovereign"),
            awakeningColorHex = 0xFFECEFF1, auraStyle = AuraStyle.KAMUI_VORTEX, hairStyle = HairStyle.SPIKY, hasHeadband = false, voicePitchHz = 148f,
            jutsus = listOf(
                j("obito_dance", "Olov Girdobi Raqsi", "Вихревой танец пламени", "Bomb Blast Dance", "Spiral olov to‘lqini", "Спиральный огненный вихрь", "Kamui spiral flame vortex", 28f, 4.5f, 145f, 1, JutsuType.PROJECTILE, 0xFFFF5722, 0xFFFFC107, 1.35f),
                j("obito_phase", "Kamui Soya Sakrashi", "Телепорт Камуи", "Kamui Phantom Strike", "G‘oyib bo‘lib orqadan zarba beradi", "Исчезновение и удар сзади", "Phase warp ambush strike", 38f, 6.0f, 190f, 6, JutsuType.DASH_STRIKE, 0xFFE63946, 0xFF1F2937, 1.35f),
                j("obito_chains", "Gedo Zanjirlari", "Цепи статуи Гедо", "Demonic Statue Chains", "Chakrali zanjir portlashi", "Взрыв цепей чакры", "Cursed chakra chain eruption", 50f, 7.8f, 240f, 15, JutsuType.AREA_BLAST, 0xFF9B59B6, 0xFFE63946, 1.55f)
            ),
            ultimateJutsu = j("obito_ult", "Nunoboko: Haqiqat Qilichi", "Меч Нунобоко", "Sword of Nunoboko", "Qora Haqiqat Sharlari zarbasi", "Удар сферами истины", "Cinematic Truth-Seeking Orb annihilation", 90f, 14f, 480f, 1, JutsuType.BEAM_BARRAGE, 0xFF1F2937, 0xFF9B59B6, 2.4f, ult = true),
            skins = buildSkins("obito", 0xFF2B2D42, 0xFF1A1B26, 0xFFFF6B1A, 0xFF1E272E, 0xFFF5CBA7, 0xFFE63946, cloak = 0xFF1F2430, hasCloakDefault = true)
        ),

        ShinobiDef(
            id = "hashirama",
            name = "Hashirama Senju",
            title = lt("Shinobi Xudosi", "Бог шиноби", "First Hokage"),
            isStarter = false, unlockCoins = 1500, unlockRankStage = 12,
            baseHp = 1240f, baseChakra = 135f, baseAttack = 82f, baseDefense = 55f, baseSpeed = 6.9f,
            fightingStyle = lt("Yog‘och Usuli va Donishmand", "Стихия дерева", "Wood Style & Sage Might"),
            awakeningName = lt("Donishmand Yog‘och Rejimi", "Режим отшельника Хаширамы", "Sage Mode: Wood Colossus"),
            awakeningColorHex = 0xFF2ECC71, auraStyle = AuraStyle.WOOD_SAGE, hairStyle = HairStyle.LONG_STRAIGHT, hasHeadband = true, voicePitchHz = 142f,
            jutsus = listOf(
                j("hashi_dragon", "Yog‘och Ajdari", "Деревянный дракон", "Wood Style: Wood Dragon", "Chakra yutuvchi ajdar hujumi", "Атака деревянного дракона", "Surging wooden dragon strike", 28f, 4.5f, 148f, 1, JutsuType.PROJECTILE, 0xFF27AE60, 0xFF8D6E63, 1.35f),
                j("hashi_forest", "Chuqur O‘rmon Paydosi", "Рождение густого леса", "Deep Forest Emergence", "Arenani daraxt ildizlari bilan qamraydi", "Корни захватывают арену", "Erupting wood pillars arena blast", 40f, 6.5f, 200f, 6, JutsuType.AREA_BLAST, 0xFF1E8449, 0xFF6D4C41, 1.55f),
                j("hashi_golem", "Yog‘och Golem Mushti", "Кулак деревянного голема", "Wood Golem Smash", "Kuchli oldinga musht zarbasi", "Удар деревянного голема", "Colossal wood golem charge", 52f, 8.0f, 255f, 15, JutsuType.DASH_STRIKE, 0xFF2ECC71, 0xFFD4AC6E, 1.7f)
            ),
            ultimateJutsu = j("hashi_ult", "Ming Qo‘lli Budda Zarbasi", "Тысяча рук Будды", "Sage Art: True Several Thousand Hands", "Minglab zarba beruvchi muqaddas haykal", "Сокрушительный шквал тысячи рук", "Cinematic Thousand-Armed barrage", 95f, 15f, 500f, 1, JutsuType.BEAM_BARRAGE, 0xFF2ECC71, 0xFFFFB703, 2.5f, ult = true),
            skins = buildSkins("hashirama", 0xFF922B21, 0xFF1C2833, 0xFF27AE60, 0xFF17202A, 0xFFF5CBA7, 0xFFFFB703)
        ),

        ShinobiDef(
            id = "tobirama",
            name = "Tobirama Senju",
            title = lt("Ikkinchi Hokage", "Второй Хокаге", "Second Hokage"),
            isStarter = false, unlockCoins = 1000, unlockRankStage = 8,
            baseHp = 1060f, baseChakra = 125f, baseAttack = 74f, baseDefense = 46f, baseSpeed = 7.7f,
            fightingStyle = lt("Suv Ajdari va Uchuvchi Raijin", "Стихия воды и Летящий бог грома", "Water Dragon & Flying Raijin"),
            awakeningName = lt("Suv va Fazoviy Tezlik", "Пространственный режим", "Flying Raijin Overdrive"),
            awakeningColorHex = 0xFF3498DB, auraStyle = AuraStyle.WATER_DRAGON_AURA, hairStyle = HairStyle.SPIKY, hasHeadband = true, voicePitchHz = 155f,
            jutsus = listOf(
                j("tobi_dragon", "Suv Ajdari Snaryadi", "Водяной дракон", "Water Style: Water Dragon", "Tezkor suv ajdari otiladi", "Мощный водяной дракон", "High-pressure water dragon blast", 25f, 4.2f, 134f, 1, JutsuType.PROJECTILE, 0xFF2980B9, 0xFFE0F7FA, 1.25f),
                j("tobi_raijin", "Uchuvchi Raijin Kesimi", "Летящий бог грома: Разрез", "Flying Raijin Slash", "Zumda paydo bo‘lib qilich uradi", "Мгновенная телепортация с ударом", "Instant teleport sword strike", 36f, 5.5f, 184f, 5, JutsuType.DASH_STRIKE, 0xFF00D4FF, 0xFFFFFFFF, 1.3f),
                j("tobi_wall", "Suv To‘lqini Portlashi", "Водяной вал", "Water Shockwave", "Suv zarba to‘lqini", "Взрывная волна воды", "Tidal arena shockwave", 48f, 7.5f, 232f, 14, JutsuType.AREA_BLAST, 0xFF1ABC9C, 0xFF2980B9, 1.55f)
            ),
            ultimateJutsu = j("tobi_ult", "O‘zaro Portlovchi Muhrlar", "Взаимные взрывные печати", "Tandem Paper Bombs", "Cheksiz zanjirli portlashlar", "Бесконечная цепь взрывов", "Cinematic infinite paper bomb detonation", 90f, 14f, 455f, 1, JutsuType.AREA_BLAST, 0xFF3498DB, 0xFFFF6B1A, 2.3f, ult = true),
            skins = buildSkins("tobirama", 0xFF2980B9, 0xFF1B2631, 0xFFECF0F1, 0xFFCFD8DC, 0xFFF5CBA7, 0xFF00D4FF)
        ),

        ShinobiDef(
            id = "minato",
            name = "Minato Namikaze",
            title = lt("Sariq Chaqmoq", "Жёлтая Молния Конохи", "Yellow Flash of the Leaf"),
            isStarter = false, unlockCoins = 1250, unlockRankStage = 11,
            baseHp = 1040f, baseChakra = 130f, baseAttack = 77f, baseDefense = 43f, baseSpeed = 8.4f,
            fightingStyle = lt("Fazoviy teleport va Rasengan", "Телепортация и Расенган", "Instant teleport kunai & Rasengan"),
            awakeningName = lt("Oltin Kurama Chaqmog‘i", "Золотой покров Курамы", "Golden Kurama Link"),
            awakeningColorHex = 0xFFFFD166, auraStyle = AuraStyle.FLYING_RAIJIN_GOLD, hairStyle = HairStyle.SPIKY, hasHeadband = true, voicePitchHz = 178f,
            jutsus = listOf(
                j("minato_kunai", "Raijin Kunai Yomg‘iri", "Кунаи Летящего бога", "Flying Raijin Kunai", "Belgilangan kunailarni otadi", "Бросок меченых кунаев", "Marked teleport kunai volley", 24f, 3.8f, 128f, 1, JutsuType.PROJECTILE, 0xFFFFB703, 0xFFFFFFFF, 1.15f),
                j("minato_flash", "Sariq Chaqmoq Rasengani", "Расенган Жёлтой Молнии", "Flying Raijin Level 2", "Teleport orqali tepadan Rasengan", "Телепорт и Расенган сверху", "Teleport above & slam Rasengan", 36f, 5.2f, 190f, 5, JutsuType.DASH_STRIKE, 0xFF00E5FF, 0xFFFFD166, 1.35f),
                j("minato_barrier", "Fazoviy Qalqon", "Пространственный барьер", "Guiding Thunder Barrier", "Hujumni qaytaruvchi chakra qalqoni", "Перенаправление атаки", "Space-time deflection dome", 44f, 7.0f, 195f, 14, JutsuType.DEFENSE_COUNTER, 0xFFFFD166, 0xFF00D4FF, 1.45f)
            ),
            ultimateJutsu = j("minato_ult", "Spiralling Flash Super Dance", "Супер-танец Летящего бога", "Flying Raijin: Jiku Shippu", "6 ta kunai orasida chaqmoq kombo", "Молниеносная серия между кунаями", "Cinematic multi-teleport flash combo", 90f, 14f, 475f, 1, JutsuType.BEAM_BARRAGE, 0xFFFFD166, 0xFF00E5FF, 2.35f, ult = true),
            skins = buildSkins("minato", 0xFF2E5A3C, 0xFF1F2937, 0xFFFF6B1A, 0xFFFFD166, 0xFFF5CBA7, 0xFF00E5FF, cloak = 0xFFF8FAFC, hasCloakDefault = true)
        ),

        ShinobiDef(
            id = "jiraiya",
            name = "Jiraiya",
            title = lt("Qurbaqa Donishmandi", "Жабий Отшельник", "Gallant Toad Sage"),
            isStarter = false, unlockCoins = 900, unlockRankStage = 7,
            baseHp = 1140f, baseChakra = 125f, baseAttack = 75f, baseDefense = 48f, baseSpeed = 6.7f,
            fightingStyle = lt("Donishmand san’ati va Olov", "Искусство Отшельника", "Sage Art Rasengan & Toad Flame"),
            awakeningName = lt("Tog‘ Donishmandi Rejimi", "Режим Отшельника", "Mount Myoboku Sage Mode"),
            awakeningColorHex = 0xFFE74C3C, auraStyle = AuraStyle.SAGE_TOAD, hairStyle = HairStyle.WILD_MANE, hasHeadband = true, voicePitchHz = 140f,
            jutsus = listOf(
                j("jiraiya_flame", "Qurbaqa Olovi To‘lqini", "Жабье пламя", "Toad Oil Flame Bullet", "Katta alangali oqim", "Струя пламени", "Roaring sage oil inferno", 26f, 4.3f, 136f, 1, JutsuType.PROJECTILE, 0xFFFF5722, 0xFFFFB703, 1.3f),
                j("jiraiya_hair", "Sher Yoli Qalqoni", "Львиная грива игл", "Needle Jizo Shield", "Soch tikanlari bilan himoya va zarba", "Шипы волос защиты", "Spiky chakra mane counter", 35f, 5.8f, 175f, 5, JutsuType.DEFENSE_COUNTER, 0xFFECF0F1, 0xFFE63946, 1.4f),
                j("jiraiya_rasengan", "Donishmand Ulkan Rasengan", "Сверхбольшой Расенган", "Sage Art: Ultra-Big Ball Rasengan", "Bahaybat Rasengan zarbasi", "Колоссальный Расенган", "Colossal sage-infused Rasengan", 52f, 8.0f, 255f, 15, JutsuType.AREA_BLAST, 0xFF00D4FF, 0xFFFF6B1A, 1.75f)
            ),
            ultimateJutsu = j("jiraiya_ult", "Senpo: Goemon Portlashi", "Сэнпо: Гоэмон", "Sage Art: Bath of Boiling Oil", "Olov, shamol va moyning ulkan portlashi", "Комбинированный взрыв отшельника", "Cinematic triple-element sage inferno", 90f, 14f, 460f, 1, JutsuType.BEAM_BARRAGE, 0xFFFF4500, 0xFFFFD166, 2.35f, ult = true),
            skins = buildSkins("jiraiya", 0xFF27AE60, 0xFF2C3E50, 0xFFC0392B, 0xFFECEFF1, 0xFFF5CBA7, 0xFFFF6B1A, cloak = 0xFFC0392B, hasCloakDefault = true)
        ),

        ShinobiDef(
            id = "orochimaru",
            name = "Orochimaru",
            title = lt("Abadiy Ilon Sannini", "Змеиный Саннин", "Serpent Sannin"),
            isStarter = false, unlockCoins = 950, unlockRankStage = 7,
            baseHp = 1070f, baseChakra = 130f, baseAttack = 73f, baseDefense = 47f, baseSpeed = 7.0f,
            fightingStyle = lt("Kusanagi qilichi va Ilonlar", "Меч Кусанаги и змеи", "Kusanagi blade & Serpent surge"),
            awakeningName = lt("Oq Ilon Qiyofasi", "Белая змея", "True White Serpent"),
            awakeningColorHex = 0xFF9B59B6, auraStyle = AuraStyle.SNAKE_SAGE, hairStyle = HairStyle.LONG_STRAIGHT, hasHeadband = false, voicePitchHz = 148f,
            jutsus = listOf(
                j("oro_snakes", "Yashirin Ilon Qo‘llari", "Скрытые руки змей", "Hidden Shadow Snake Hands", "Ilonlar to‘lqini otadi", "Удар теневых змей", "Striking shadow serpent volley", 25f, 4.2f, 130f, 1, JutsuType.PROJECTILE, 0xFF8E44AD, 0xFF2ECC71, 1.2f),
                j("oro_kusanagi", "Kusanagi Teshuvchi Qilich", "Меч Кусанаги", "Kusanagi Sky Piercer", "Uzoq masofali qilich zarbasi", "Выпад мечом Кусанаги", "High-speed Kusanagi lunge", 36f, 5.5f, 185f, 5, JutsuType.DASH_STRIKE, 0xFF00D4FF, 0xFF9B59B6, 1.35f),
                j("oro_rashomon", "Rashomon Darvozasi", "Врата Рашомон", "Triple Rashomon Barrier", "Zarbalarni to‘suvchi temir qalqon", "Защитные врата Рашомон", "Iron demon gate defense counter", 46f, 7.5f, 200f, 14, JutsuType.DEFENSE_COUNTER, 0xFF636E72, 0xFF8E44AD, 1.5f)
            ),
            ultimateJutsu = j("oro_ult", "Sakkiz Boshli Ajdaho Jutsusi", "Восьмиглавый змей", "Eight Branches Technique", "Ulkan ilonlar bo‘roni zarbasi", "Атака гигантского змея", "Cinematic Eight-Headed Serpent crush", 90f, 14f, 455f, 1, JutsuType.BEAM_BARRAGE, 0xFF8E44AD, 0xFFE63946, 2.3f, ult = true),
            skins = buildSkins("orochimaru", 0xFFD5DBDB, 0xFF1F2937, 0xFF8E44AD, 0xFF111118, 0xFFEBF5FB, 0xFFF1C40F)
        ),

        ShinobiDef(
            id = "pain",
            name = "Pain / Nagato",
            title = lt("Olti Yo‘l Rinnegan", "Пейн: Шесть Путей", "God of Rinnegan"),
            isStarter = false, unlockCoins = 1300, unlockRankStage = 9,
            baseHp = 1120f, baseChakra = 135f, baseAttack = 79f, baseDefense = 49f, baseSpeed = 7.1f,
            fightingStyle = lt("Gravitatsiya to‘lqinlari", "Гравитация Риннегана", "Almighty Push & Universal Pull"),
            awakeningName = lt("Olti Yo‘l Birligi", "Абсолютный Риннеган", "Deva Path Overload"),
            awakeningColorHex = 0xFFA29BFE, auraStyle = AuraStyle.RINNEGAN_GRAVITY, hairStyle = HairStyle.SPIKY, hasHeadband = true, voicePitchHz = 138f,
            jutsus = listOf(
                j("pain_push", "Shinra Tensei (Qudratli Itarish)", "Шинра Тенсей", "Almighty Push", "Barchani uloqtiruvchi gravitatsiya portlashi", "Гравитационная ударная волна", "360-degree gravity repulsion blast", 28f, 4.5f, 145f, 1, JutsuType.AREA_BLAST, 0xFFA29BFE, 0xFFFFFFFF, 1.45f),
                j("pain_pull", "Bansho Ten'in & Qora Nayza", "Баншо Тенъин", "Universal Pull Strike", "Raqibni tortib qora tayoqcha bilan uradi", "Притягивание и пронзание", "Gravity pull & black receiver smash", 38f, 5.8f, 192f, 6, JutsuType.DASH_STRIKE, 0xFF6C5CE7, 0xFFE63946, 1.35f),
                j("pain_summon", "Asura Raketa Bo‘roni", "Путь Асуры: Ракеты", "Asura Path Barrage", "Chakra raketalar yomg‘iri", "Залп ракет пути Асуры", "Heavy chakra missile barrage", 50f, 7.8f, 240f, 15, JutsuType.PROJECTILE, 0xFFFF6B1A, 0xFFA29BFE, 1.55f)
            ),
            ultimateJutsu = j("pain_ult", "Chibaku Tensei (Sayyora Vayronasi)", "Чибаку Тенсей", "Planetary Devastation", "Osmonga ko‘tarib ulkan tosh sharda ezadi", "Запечатывание в гигантском метеоре", "Cinematic gravity core meteor crush", 92f, 15f, 490f, 1, JutsuType.AREA_BLAST, 0xFF6C5CE7, 0xFFE63946, 2.5f, ult = true),
            skins = buildSkins("pain", 0xFF11151C, 0xFF141824, 0xFFC0392B, 0xFFFF7F50, 0xFFF5CBA7, 0xFFA29BFE, cloak = 0xFF11151C, hasCloakDefault = true)
        ),

        ShinobiDef(
            id = "gaara",
            name = "Gaara",
            title = lt("Qum Kazekage", "Казекаге Песка", "Kazekage of the Sand"),
            isStarter = false, unlockCoins = 750, unlockRankStage = 5,
            baseHp = 1100f, baseChakra = 125f, baseAttack = 70f, baseDefense = 53f, baseSpeed = 6.2f,
            fightingStyle = lt("Qum to‘lqinlari va mutlaq qalqon", "Песчаные волны и щит", "Sand Tsunami & Absolute Defense"),
            awakeningName = lt("Shukaku Qum Zirhi", "Покров Шукаку", "Shukaku Sand Armor"),
            awakeningColorHex = 0xFFD4AC6E, auraStyle = AuraStyle.SAND_ARMOR, hairStyle = HairStyle.SLICK_BACK, hasHeadband = false, voicePitchHz = 162f,
            jutsus = listOf(
                j("gaara_coffin", "Qum Tobuti (Sabaku Kyu)", "Песчаный гроб", "Sand Coffin", "Raqibni qum bilan siqib portlatadi", "Сжатие песком", "Trapping desert sand crush", 26f, 4.4f, 134f, 1, JutsuType.PROJECTILE, 0xFFD4AC6E, 0xFF8D6E63, 1.25f),
                j("gaara_shield", "Qum Mutlaq Himoyasi", "Абсолютная защита песка", "Absolute Sand Defense", "Qum qalqoni bilan zarbani qaytaradi", "Песчаный барьер", "Auto-sand dome counter pulse", 34f, 5.8f, 165f, 5, JutsuType.DEFENSE_COUNTER, 0xFFE6C288, 0xFF795548, 1.4f),
                j("gaara_tsunami", "Qum To‘foni", "Песчаное цунами", "Sand Tsunami Surge", "Keng maydonli qum to‘lqini", "Волна песка по арене", "Sweeping desert sand wave", 48f, 7.6f, 235f, 14, JutsuType.AREA_BLAST, 0xFFC89D5C, 0xFF5D4037, 1.65f)
            ),
            ultimateJutsu = j("gaara_ult", "Qum Maqbarasi Muhrlanishi", "Песчаная пирамида", "Grand Sand Mausoleum Seal", "Ulkan qum ehromi bilan bosib ezadi", "Запечатывание в гигантской пирамиде", "Cinematic colossal sand pyramid seal", 88f, 14f, 445f, 1, JutsuType.AREA_BLAST, 0xFFD4AC6E, 0xFFFFB703, 2.35f, ult = true),
            skins = buildSkins("gaara", 0xFF7B241C, 0xFF1C2833, 0xFFD4AC6E, 0xFFB03A2E, 0xFFFADBD8, 0xFF48C9B0, cloak = 0xFF7B241C, hasCloakDefault = true)
        ),

        ShinobiDef(
            id = "might_guy",
            name = "Might Guy",
            title = lt("Konoha Yashil Hayvoni", "Зелёный зверь Конохи", "Blue Beast of Konoha"),
            isStarter = false, unlockCoins = 1100, unlockRankStage = 8,
            baseHp = 1150f, baseChakra = 105f, baseAttack = 82f, baseDefense = 46f, baseSpeed = 8.1f,
            fightingStyle = lt("Sof Taijutsu va 8 Darvoza", "Тайдзюцу Восьми Врат", "Pure Taijutsu & Eight Gates"),
            awakeningName = lt("Sakkizinchi O‘lim Darvozasi", "Восьмые Врата Смерти", "Eighth Gate of Death"),
            awakeningColorHex = 0xFFFF2E4C, auraStyle = AuraStyle.EIGHT_GATES_RED, hairStyle = HairStyle.SHORT_BOB, hasHeadband = true, voicePitchHz = 158f,
            jutsus = listOf(
                j("guy_entry", "Dinamik Kirish", "Динамичный вход", "Dynamic Entry", "Uchib beriladigan kuchli tepki", "Стремительный удар ногой", "Rocket flying kick smash", 22f, 3.8f, 138f, 1, JutsuType.DASH_STRIKE, 0xFF2ECC71, 0xFFFFFFFF, 1.25f),
                j("guy_peacock", "Tonggi Tovus", "Утренний павлин", "Morning Peacock", "Olovli mushtlar yomg‘iri", "Огненный шквал ударов", "Blazing supersonic punch barrage", 36f, 5.5f, 195f, 5, JutsuType.BEAM_BARRAGE, 0xFFFF6B1A, 0xFFFFD166, 1.45f),
                j("guy_tiger", "Peshin Yo‘lbarsi (Hirudora)", "Дневной тигр", "Daytime Tiger", "Havoni yoruvchi ulkan zarba to‘lqini", "Ударная волна тигра", "Compressed air tiger shockwave", 50f, 7.5f, 260f, 15, JutsuType.PROJECTILE, 0xFF00D4FF, 0xFFFFFFFF, 1.75f)
            ),
            ultimateJutsu = j("guy_ult", "Tungi Guy (Yagai)", "Ночной Гай", "Night Guy: Crimson Dragon", "Qon-qizil ajdaho shaklidagi afsonaviy zarba", "Легендарный удар алого дракона", "Cinematic crimson dragon space-bending kick", 92f, 15f, 505f, 1, JutsuType.DASH_STRIKE, 0xFFE63946, 0xFFFFB703, 2.5f, ult = true),
            skins = buildSkins("might_guy", 0xFF1E8449, 0xFF1E8449, 0xFFFF6B1A, 0xFF111118, 0xFFF5CBA7, 0xFFFF2E4C)
        ),

        ShinobiDef(
            id = "killer_bee",
            name = "Killer Bee",
            title = lt("Sakkiz Dumli Repper", "Восьмихвостый Джинчурики", "Eight-Tails Jinchuriki"),
            isStarter = false, unlockCoins = 850, unlockRankStage = 6,
            baseHp = 1160f, baseChakra = 120f, baseAttack = 75f, baseDefense = 49f, baseSpeed = 7.3f,
            fightingStyle = lt("7 Qilich raqsi va Lariat", "7 клинков и Лариат", "Seven Swords Acrobatics & Lariat"),
            awakeningName = lt("Gyuki Bijuu Rejimi", "Покров Гьюки", "Eight-Tails Chakra Mode"),
            awakeningColorHex = 0xFFFF3F34, auraStyle = AuraStyle.EIGHT_TAILS_INK, hairStyle = HairStyle.SPIKY, hasHeadband = true, voicePitchHz = 145f,
            jutsus = listOf(
                j("bee_lariat", "Chaqmoq Lariat", "Лариат молнии", "Lightning Lariat", "Yashin tezligida tirsak zarbasi", "Молниеносный рывок", "High-impact lightning lariat dash", 25f, 4.0f, 138f, 1, JutsuType.DASH_STRIKE, 0xFFFF3F34, 0xFF00D4FF, 1.25f),
                j("bee_acrobat", "Yetti Qilich Bo‘roni", "Танец семи клинков", "Seven Swords Dance", "Aylanuvchi qilichlar kombo", "Вихрь семи мечей", "Spinning seven-blade frenzy", 36f, 5.5f, 188f, 5, JutsuType.AREA_BLAST, 0xFF00D4FF, 0xFFFFFFFF, 1.4f),
                j("bee_ink", "Siyoh Klonlari", "Чернильные клоны", "Octopus Ink Clone", "Qora siyoh bilan chalg‘itib uradi", "Чернильная атака", "Ink explosion & clone rush", 46f, 7.2f, 225f, 14, JutsuType.CLONE_SWARM, 0xFF1F2937, 0xFFFF3F34, 1.45f)
            ),
            ultimateJutsu = j("bee_ult", "Bijuu Bomba: Sakkiz Dum", "Бомба Хвостатого", "Tailed Beast Ball", "Ulkan qora-binafsha chakra shari", "Колоссальный шар чакры", "Cinematic Gyuki Tailed Beast Bomb", 90f, 14f, 465f, 1, JutsuType.BEAM_BARRAGE, 0xFF8E44AD, 0xFFFF3F34, 2.4f, ult = true),
            skins = buildSkins("killer_bee", 0xFFECF0F1, 0xFF1F2937, 0xFFE63946, 0xFFFFF3B0, 0xFF8D5524, 0xFFFF3F34)
        ),

        ShinobiDef(
            id = "shisui",
            name = "Shisui Uchiha",
            title = lt("Teleporter Shisui", "Шисуи Телепортер", "Shisui of the Body Flicker"),
            isStarter = false, unlockCoins = 1150, unlockRankStage = 9,
            baseHp = 1010f, baseChakra = 125f, baseAttack = 77f, baseDefense = 42f, baseSpeed = 8.3f,
            fightingStyle = lt("Tana Miltillashi va Yashil Susanoo", "Мерцание тела и Сусаноо", "Body Flicker speed & Emerald Susanoo"),
            awakeningName = lt("Zumrad Susanoo", "Изумрудное Сусаноо", "Emerald Susanoo"),
            awakeningColorHex = 0xFF2ECC71, auraStyle = AuraStyle.PERFECT_SUSANOO, hairStyle = HairStyle.SPIKY, hasHeadband = true, voicePitchHz = 172f,
            jutsus = listOf(
                j("shisui_flicker", "Tana Miltillashi Zarbasi", "Мерцающий удар", "Body Flicker Mirage", "Ko‘z ilg‘amas tezlikda klon zarbasi", "Скоростной мираж", "Afterimage multi-angle blitz", 25f, 4.0f, 134f, 1, JutsuType.CLONE_SWARM, 0xFF2ECC71, 0xFFE63946, 1.25f),
                j("shisui_halo", "Halo Raqsi Olov Qilichi", "Огненный танец клинка", "Halo Dance", "Olovli aylana qilich zarbasi", "Огненный взмах", "Blazing emerald-fire sword arc", 36f, 5.5f, 186f, 5, JutsuType.DASH_STRIKE, 0xFFFF5722, 0xFF2ECC71, 1.35f),
                j("shisui_tsukumo", "Susanoo: Tsukumo Igna Yomg‘iri", "Иглы Сусаноо", "Susanoo: Tsukumo", "Yashil chakra nayzalari yomg‘iri", "Шквал чакровых игл", "Emerald Susanoo needle storm", 50f, 7.6f, 248f, 15, JutsuType.PROJECTILE, 0xFF2ECC71, 0xFFFFFFFF, 1.6f)
            ),
            ultimateJutsu = j("shisui_ult", "Kotoamatsukami: Zumrad Qalqon", "Котоамацуками", "Kotoamatsukami: Emerald Storm", "Mangekyo genjutsu va Susanoo nayzasi", "Абсолютное гендзюцу Учиха", "Cinematic Mangekyo Emerald Susanoo", 90f, 14f, 470f, 1, JutsuType.BEAM_BARRAGE, 0xFF2ECC71, 0xFFE63946, 2.35f, ult = true),
            skins = buildSkins("shisui", 0xFF1F2937, 0xFF141824, 0xFF2ECC71, 0xFF17202A, 0xFFF5CBA7, 0xFFE63946)
        ),

        ShinobiDef(
            id = "deidara",
            name = "Deidara",
            title = lt("Portlash San’atkori", "Художник взрыва", "Art is an Explosion"),
            isStarter = false, unlockCoins = 800, unlockRankStage = 5,
            baseHp = 970f, baseChakra = 125f, baseAttack = 74f, baseDefense = 40f, baseSpeed = 7.1f,
            fightingStyle = lt("Portlovchi gil qushlari", "Взрывная глина", "Explosive Clay Barrage"),
            awakeningName = lt("C2 Ajdar Rejimi", "Глиняный дракон C2", "C2 Clay Dragon Barrage"),
            awakeningColorHex = 0xFFFFB703, auraStyle = AuraStyle.CLAY_EXPLOSION, hairStyle = HairStyle.PONYTAIL, hasHeadband = true, voicePitchHz = 205f,
            jutsus = listOf(
                j("dei_spiders", "C1 Portlovchi Qushlar", "Взрывные птицы C1", "C1 Detonating Clay", "Uchuvchi portlovchi gil snaryadlari", "Залп взрывных птиц", "Homing explosive clay birds", 24f, 4.0f, 130f, 1, JutsuType.PROJECTILE, 0xFFFFB703, 0xFFFF4500, 1.25f),
                j("dei_c2", "C2 Gil Ajdari", "Дракон C2", "C2 Dragon Missile", "Katta portlovchi bomba otadi", "Большой взрывной снаряд", "Giant clay dragon blast", 36f, 5.8f, 185f, 5, JutsuType.AREA_BLAST, 0xFFFF6B1A, 0xFFFFD166, 1.45f),
                j("dei_c3", "C3 Osmon Bombasi", "Бомба C3", "C3 Mega Detonation", "Arenani larzaga keltiruvchi portlash", "Мощнейший взрыв сверху", "High-yield arena explosion", 50f, 7.8f, 245f, 14, JutsuType.AREA_BLAST, 0xFFE63946, 0xFFFFB703, 1.7f)
            ),
            ultimateJutsu = j("dei_ult", "C0: Yakuniy San’at Portlashi", "C0: Искусство — это взрыв!", "C0: Ultimate Art Explosion", "Butun maydonni qoplovchi oltin-qizil portlash", "Грандиозный финальный взрыв", "Cinematic blinding art detonation", 90f, 14f, 465f, 1, JutsuType.AREA_BLAST, 0xFFFFD166, 0xFFE63946, 2.5f, ult = true),
            skins = buildSkins("deidara", 0xFF11151C, 0xFF141824, 0xFFC0392B, 0xFFF4D03F, 0xFFF5CBA7, 0xFF00D4FF, cloak = 0xFF11151C, hasCloakDefault = true)
        ),

        ShinobiDef(
            id = "sasori",
            name = "Sasori",
            title = lt("Qizil Qum Qo‘g‘irchoqchisi", "Сасори Красного Песка", "Master of the Red Sand"),
            isStarter = false, unlockCoins = 850, unlockRankStage = 6,
            baseHp = 1030f, baseChakra = 120f, baseAttack = 72f, baseDefense = 48f, baseSpeed = 6.7f,
            fightingStyle = lt("Temir qum va 100 qo‘g‘irchoq", "Железный песок и куклы", "Iron Sand & Puppet Army"),
            awakeningName = lt("Yuz Qo‘g‘irchoq Tomoshasi", "Сотня марионеток", "Performance of 100 Puppets"),
            awakeningColorHex = 0xFFC0392B, auraStyle = AuraStyle.PUPPET_THREADS, hairStyle = HairStyle.SHORT_BOB, hasHeadband = true, voicePitchHz = 188f,
            jutsus = listOf(
                j("sasori_needle", "Zaharli Igna Yomg‘iri", "Ядовитые иглы", "Poison Senbon Volley", "Tezkor zaharli ignalar oqimi", "Залп ядовитых игл", "Rapid toxic senbon barrage", 24f, 4.0f, 128f, 1, JutsuType.PROJECTILE, 0xFF8E44AD, 0xFFC0392B, 1.2f),
                j("sasori_iron", "Temir Qum Piramidasi", "Железный песок", "Iron Sand Gathering Assault", "Qora temir shakl bilan og‘ir zarba", "Удар железным песком", "Magnetic iron sand crush", 36f, 5.8f, 185f, 5, JutsuType.DASH_STRIKE, 0xFF2C3E50, 0xFF9B59B6, 1.45f),
                j("sasori_flame", "Qizil Sirli Olov Oqimi", "Огнемёт куклы", "Puppet Flame Jet", "Uzun olov oqimi hujumi", "Струя огня", "Focused scorch flamethrower", 48f, 7.5f, 235f, 14, JutsuType.BEAM_BARRAGE, 0xFFFF5722, 0xFFC0392B, 1.55f)
            ),
            ultimateJutsu = j("sasori_ult", "Qizil Sirli Texnika: 100 Qo‘g‘irchoq", "Сотня марионеток", "Red Secret: Hundred Puppets", "Qizil chakra iplari bilan halokatli hujum", "Штурм ста марионеток", "Cinematic hundred-puppet swarm blitz", 90f, 14f, 455f, 1, JutsuType.CLONE_SWARM, 0xFFC0392B, 0xFF8E44AD, 2.35f, ult = true),
            skins = buildSkins("sasori", 0xFF11151C, 0xFF141824, 0xFFC0392B, 0xFFE74C3C, 0xFFFADBD8, 0xFF8D6E63, cloak = 0xFF11151C, hasCloakDefault = true)
        ),

        ShinobiDef(
            id = "kaguya",
            name = "Kaguya Otsutsuki",
            title = lt("Chakraning Onasi", "Богиня Чакры", "Progenitor of Chakra"),
            isStarter = false, unlockCoins = 2000, unlockRankStage = 15,
            baseHp = 1300f, baseChakra = 150f, baseAttack = 86f, baseDefense = 56f, baseSpeed = 7.4f,
            fightingStyle = lt("O‘lchovlar almashinuvi va Kengash", "Пространство и кости праха", "Ash Bones & Expansive Truth Orb"),
            awakeningName = lt("Ilohiy Otsutsuki Qudrati", "Божественная сила Ооцуцуки", "Divine Chakra Resonance"),
            awakeningColorHex = 0xFFE0FFFF, auraStyle = AuraStyle.OTSUKSUKI_DIVINE, hairStyle = HairStyle.CROWN_HORNS, hasHeadband = false, voicePitchHz = 250f,
            jutsus = listOf(
                j("kaguya_ash", "Kulga Aylantiruvchi Suyak", "Убийственные кости праха", "All-Killing Ash Bones", "O‘ta xavfli o‘tkir snaryad", "Смертоносные кости праха", "Piercing dimensional ash bone volley", 28f, 4.4f, 152f, 1, JutsuType.PROJECTILE, 0xFFECEFF1, 0xFFE63946, 1.35f),
                j("kaguya_vac", "Sakson Xudolar Havo Mushti", "Восемьдесят богов вакуума", "Eighty Gods Vacuum Attack", "Ko‘plab ilohiy zarba to‘lqinlari", "Шквал вакуумных кулаков", "Multi-fist divine vacuum storm", 42f, 6.2f, 215f, 6, JutsuType.BEAM_BARRAGE, 0xFF00E5FF, 0xFFFFFFFF, 1.6f),
                j("kaguya_lava", "O‘lchov Portlashi: Lava & Muz", "Сдвиг измерений", "Amenominaka Shift", "Muz va olov to‘lqinli arena zarbasi", "Ледяной и огненный взрыв", "Dual ice-magma dimensional blast", 54f, 8.2f, 270f, 16, JutsuType.AREA_BLAST, 0xFF00D4FF, 0xFFFF4500, 1.75f)
            ),
            ultimateJutsu = j("kaguya_ult", "Kengayuvchi Haqiqat Sharchasi", "Расширяющийся шар истины", "Expansive Truth-Seeking Orb", "Borliqni yutuvchi ulkan qora-oq shar", "Колоссальный шар разрушения", "Cinematic cosmic Truth-Seeking Orb", 95f, 15f, 525f, 1, JutsuType.AREA_BLAST, 0xFF1A1A2E, 0xFF00E5FF, 2.7f, ult = true),
            skins = buildSkins("kaguya", 0xFFF8FAFC, 0xFFEDE7F6, 0xFF7E57C2, 0xFFE3F2FD, 0xFFFDFEFE, 0xFFE63946, cloak = 0xFFF8FAFC, hasCloakDefault = true)
        ),

        ShinobiDef(
            id = "hagoromo",
            name = "Hagoromo Otsutsuki",
            title = lt("Olti Yo‘l Donishmandi", "Мудрец Шести Путей", "Sage of Six Paths"),
            isStarter = false, unlockCoins = 1800, unlockRankStage = 14,
            baseHp = 1250f, baseChakra = 145f, baseAttack = 83f, baseDefense = 54f, baseSpeed = 7.2f,
            fightingStyle = lt("Rinnegan va Haqiqat Sharlari", "Сферы истины и Риннеган", "Truth-Seeking Orbs & Yin-Yang"),
            awakeningName = lt("Mutlaq Olti Yo‘l Nuri", "Сияние Шести Путей", "Transcendent Sage"),
            awakeningColorHex = 0xFFFFD166, auraStyle = AuraStyle.OTSUKSUKI_DIVINE, hairStyle = HairStyle.CROWN_HORNS, hasHeadband = false, voicePitchHz = 132f,
            jutsus = listOf(
                j("hago_orbs", "Haqiqat Sharlari Zarbasi", "Сферы поиска истины", "Truth-Seeking Orb Strike", "Qora chakra sharlarini yo‘naltiradi", "Удар сферами истины", "Orbiting black orb barrage", 28f, 4.4f, 148f, 1, JutsuType.PROJECTILE, 0xFF111827, 0xFFFFD166, 1.35f),
                j("hago_thunder", "Yin-Yang Chaqmoq Yuborishi", "Молния Инь-Ян", "Six Paths Lightning Dispatch", "Osmon chaqmog‘i zarbasi", "Небесная молния", "Twin-polarity lightning blast", 40f, 6.0f, 205f, 6, JutsuType.AREA_BLAST, 0xFFA29BFE, 0xFFFFD166, 1.55f),
                j("hago_staff", "Shakujo Muqaddas Zarbasi", "Удар посохом Шакуджо", "Six Paths Staff Sweep", "Oltin tayoq bilan aylanma zarba", "Взмах священным посохом", "Golden staff shockwave sweep", 50f, 7.6f, 250f, 15, JutsuType.DASH_STRIKE, 0xFFFFB703, 0xFFFFFFFF, 1.65f)
            ),
            ultimateJutsu = j("hago_ult", "Barcha Narsani Yaratish: Chibaku", "Сотворение всего сущего", "Creation of All Things", "Oy va quyosh muhrlari portlashi", "Печать солнца и луны", "Cinematic Six Paths Sun-Moon Cataclysm", 95f, 15f, 505f, 1, JutsuType.BEAM_BARRAGE, 0xFFFFD166, 0xFFA29BFE, 2.55f, ult = true),
            skins = buildSkins("hagoromo", 0xFFF5F5F5, 0xFF34495E, 0xFF8E44AD, 0xFFD7CCC8, 0xFFF5CBA7, 0xFFA29BFE, cloak = 0xFFF5F5F5, hasCloakDefault = true)
        )
    )

    val starterShinobi: List<ShinobiDef> = allShinobi.filter { it.isStarter }

    fun getShinobi(id: String): ShinobiDef = allShinobi.find { it.id == id } ?: allShinobi.first()

    val weapons: List<WeaponDef> = listOf(
        WeaponDef("shuriken_basic", lt("Oddiy Shuriken", "Обычный сюрикен", "Standard Shuriken"), lt("Yengil va muvozanatli boshlang‘ich qurol", "Лёгкое стартовое оружие", "Balanced starter ninja star"), 0, 1, 0, 0f, 0f, 0xFFB0BEC5, "SHURIKEN"),
        WeaponDef("kunai_steel", lt("Po‘lat Kunai", "Стальной кунай", "Forged Steel Kunai"), lt("+5 Hujum kuchi", "+5 к силе атаки", "+5 Attack Power"), 200, 1, 5, 0.1f, 0.4f, 0xFFCFD8DC, "KUNAI"),
        WeaponDef("demon_wind_shuriken", lt("Fuma Shuriken", "Фума сюрикен", "Demon Wind Shuriken"), lt("+10 Hujum, +0.2 Tezlik", "+10 атака, +0.2 скорость", "+10 Attack, +0.2 Speed"), 450, 3, 10, 0.2f, 0.8f, 0xFF90A4AE, "FUMA"),
        WeaponDef("chakra_blade", lt("Chakra Qilich", "Чакровый клинок", "Asuma Chakra Blade"), lt("+14 Hujum, +1.5 Chakra/s", "+14 атака, +1.5 чакра/с", "+14 Attack, +1.5 Chakra/s"), 750, 6, 14, 0.25f, 1.5f, 0xFF00D4FF, "BLADE"),
        WeaponDef("explosive_kunai_pack", lt("Portlovchi Muhr To‘plami", "Взрывные кунаи", "Explosive Tag Kunai"), lt("+18 Hujum, +0.3 Tezlik", "+18 атака, +0.3 скорость", "+18 Attack, +0.3 Speed"), 1100, 10, 18, 0.3f, 1.8f, 0xFFFF6B1A, "EXPLOSIVE"),
        WeaponDef("executioner_blade", lt("Kubikiribocho Qilichi", "Обезглавливатель", "Executioner's Blade"), lt("+24 Hujum, og‘ir zarba", "+24 к атаке", "+24 Heavy Attack"), 1550, 15, 24, 0.15f, 2.0f, 0xFF78909C, "GREATSWORD"),
        WeaponDef("flying_raijin_kunai", lt("Uchuvchi Raijin Kunai", "Кунай Летящего бога", "Flying Raijin Kunai"), lt("+22 Hujum, +0.55 Tezlik, +2.6 Chakra/s", "+22 атака, +0.55 скорость", "+22 Attack, +0.55 Speed, +2.6 Chakra/s"), 2100, 22, 22, 0.55f, 2.6f, 0xFFFFB703, "RAIJIN"),
        WeaponDef("samehada_cleaver", lt("Samehada Chakra Qilichi", "Меч Самехада", "Samehada Chakra Cleaver"), lt("+30 Hujum, +3.5 Chakra/s", "+30 атака, +3.5 чакра/с", "+30 Attack, +3.5 Chakra/s"), 2800, 30, 30, 0.35f, 3.5f, 0xFF6C5CE7, "SAMEHADA")
    )

    fun getWeapon(id: String): WeaponDef = weapons.find { it.id == id } ?: weapons.first()

    val rankStages: List<RankStageDef> = listOf(
        RankStageDef(1, "kiba", ArenaId.TRAINING_FIELD, AiDifficulty.GENIN, 1, 140, 150, lt("1-Sinov: Yirtqich Tish", "Этап 1: Звериный клык", "Stage 1: Wild Fang Trial")),
        RankStageDef(2, "choji", ArenaId.FOREST_ARENA, AiDifficulty.GENIN, 2, 170, 180, lt("2-Sinov: Tog‘ Qudrati", "Этап 2: Сила великана", "Stage 2: Akimichi Might")),
        RankStageDef(3, "shikamaru", ArenaId.KONOHA_VILLAGE, AiDifficulty.GENIN, 3, 200, 210, lt("3-Sinov: Soya Strategiyasi", "Этап 3: Стратегия теней", "Stage 3: Shadow Tactics")),
        RankStageDef(4, "hinata", ArenaId.TRAINING_FIELD, AiDifficulty.CHUNIN, 4, 240, 250, lt("4-Sinov: Byakugan Kafti", "Этап 4: Бьякуган", "Stage 4: Byakugan Duel")),
        RankStageDef(5, "gaara", ArenaId.HIDDEN_SAND, AiDifficulty.CHUNIN, 6, 300, 310, lt("5-Sinov: Qum Qalqoni", "Этап 5: Песчаный щит", "Stage 5: Sand Fortress")),
        RankStageDef(6, "deidara", ArenaId.ROCKY_BATTLEFIELD, AiDifficulty.CHUNIN, 8, 350, 360, lt("6-Sinov: Portlash San’ati", "Этап 6: Взрывная глина", "Stage 6: Explosive Art")),
        RankStageDef(7, "sasori", ArenaId.FOREST_OF_DEATH, AiDifficulty.CHUNIN, 10, 410, 420, lt("7-Sinov: Qizil Qo‘g‘irchoqchi", "Этап 7: Красный песок", "Stage 7: Red Puppeteer")),
        RankStageDef(8, "killer_bee", ArenaId.MOUNTAIN_BATTLEFIELD, AiDifficulty.JONIN, 12, 480, 490, lt("8-Sinov: Sakkiz Dum Ritmi", "Этап 8: Восьмихвостый", "Stage 8: Eight-Tails Rhythm")),
        RankStageDef(9, "kakashi", ArenaId.KONOHA_VILLAGE, AiDifficulty.JONIN, 14, 560, 560, lt("9-Sinov: Nusxalovchi Ninja", "Этап 9: Копирующий ниндзя", "Stage 9: Copy Ninja Test")),
        RankStageDef(10, "itachi", ArenaId.VALLEY_OF_THE_END, AiDifficulty.JONIN, 17, 660, 650, lt("10-Sinov: Qarg‘alar Illyuziyasi", "Этап 10: Иллюзия Цукуёми", "Stage 10: Crimson Tsukuyomi")),
        RankStageDef(11, "pain", ArenaId.KONOHA_VILLAGE, AiDifficulty.JONIN, 20, 780, 760, lt("11-Sinov: Olti Yo‘l Gravitatsiyasi", "Этап 11: Боль Риннегана", "Stage 11: Almighty Push")),
        RankStageDef(12, "obito", ArenaId.MOUNTAIN_BATTLEFIELD, AiDifficulty.KAGE, 23, 900, 880, lt("12-Sinov: Maskali Kamui", "Этап 12: Призрак Камуи", "Stage 12: Kamui Phantom")),
        RankStageDef(13, "hashirama", ArenaId.VALLEY_OF_THE_END, AiDifficulty.KAGE, 26, 1050, 1020, lt("13-Sinov: Shinobi Xudosi", "Этап 13: Бог шиноби", "Stage 13: Wood God")),
        RankStageDef(14, "madara", ArenaId.ROCKY_BATTLEFIELD, AiDifficulty.KAGE, 30, 1250, 1200, lt("14-Sinov: Uchiha Afsonasi", "Этап 14: Призрак Учиха", "Stage 14: Uchiha Legend")),
        RankStageDef(15, "kaguya", ArenaId.VALLEY_OF_THE_END, AiDifficulty.KAGE, 35, 1600, 1600, lt("15-Sinov: Chakraning Onasi", "Этап 15: Богиня Чакры", "Stage 15: Final Progenitor"))
    )

    val missions: List<MissionDef> = listOf(
        // Daily missions
        MissionDef("daily_battles_3", MissionCategory.DAILY,
            lt("Kunlik: 3 ta jang o‘tkazish", "Ежедневно: 3 боя", "Daily: Fight 3 Battles"),
            lt("Har qanday rejimda 3 ta jang tugating", "Завершите 3 боя в любом режиме", "Finish 3 battles in any mode"),
            3, 250, 180),
        MissionDef("daily_wins_2", MissionCategory.DAILY,
            lt("Kunlik: 2 ta g‘alaba", "Ежедневно: 2 победы", "Daily: Win 2 Battles"),
            lt("2 ta jangda g‘olib bo‘ling", "Одержите 2 победы", "Win 2 battles"),
            2, 320, 220),
        MissionDef("daily_jutsu_5", MissionCategory.DAILY,
            lt("Kunlik: 5 ta Jutsu ishlatish", "Ежедневно: 5 дзюцу", "Daily: Cast 5 Jutsus"),
            lt("Janglarda kamida 5 marta Jutsu ishlating", "Используйте дзюцу 5 раз", "Use Jutsu 5 times in combat"),
            5, 220, 150),

        // General / Combat / Training / Rank / Achievements
        MissionDef("combat_combo_10", MissionCategory.COMBAT,
            lt("Combo Ustasi (10+ zarba)", "Мастер комбо (10+ ударов)", "Combo Master (10+ Hits)"),
            lt("Bitta jangda 10 talik combo bajaring", "Выполните комбо из 10 ударов", "Reach a 10-hit combo in battle"),
            10, 400, 300),
        MissionDef("training_1", MissionCategory.TRAINING,
            lt("Birinchi Mashg‘ulot", "Первая тренировка", "First Training Session"),
            lt("Mashg‘ulot rejimida Jutsu va Combo mashq qiling", "Потренируйтесь в режиме тренировки", "Practice in Training Mode"),
            1, 200, 150),
        MissionDef("rank_5", MissionCategory.RANK,
            lt("Chunin Darajasi (Rank 5)", "Уровень Чунина (Этап 5)", "Chunin Ascent (Rank Stage 5)"),
            lt("Rank rejimida 5-bosqichni yakunlang", "Пройдите 5-й этап режима ранга", "Clear Rank Mode Stage 5"),
            5, 650, 450),
        MissionDef("rank_10", MissionCategory.RANK,
            lt("Jonin Darajasi (Rank 10)", "Уровень Джонина (Этап 10)", "Jonin Mastery (Rank Stage 10)"),
            lt("Rank rejimida 10-bosqichni yakunlang", "Пройдите 10-й этап режима ранга", "Clear Rank Mode Stage 10"),
            10, 1100, 800),
        MissionDef("ach_wins_10", MissionCategory.ACHIEVEMENT,
            lt("Yutuq: 10 ta G‘alaba", "Достижение: 10 побед", "Achievement: 10 Victories"),
            lt("Jami 10 ta jangda g‘alaba qozoning", "Выиграйте всего 10 боёв", "Achieve 10 total victories"),
            10, 800, 500),
        MissionDef("ach_awaken_3", MissionCategory.ACHIEVEMENT,
            lt("Yutuq: Awakening Kuchi", "Достижение: Сила Пробуждения", "Achievement: Awakening Power"),
            lt("Janglarda 3 marta Awakening faollashtiring", "Активируйте Пробуждение 3 раза", "Trigger Awakening 3 times"),
            3, 500, 350)
    )

    fun arenaName(arena: ArenaId): LocalizedText = when (arena) {
        ArenaId.KONOHA_VILLAGE -> lt("Konoha Qishlog‘i", "Деревня Коноха", "Konoha Village")
        ArenaId.FOREST_OF_DEATH -> lt("O‘lim O‘rmoni", "Лес Смерти", "Forest of Death")
        ArenaId.VALLEY_OF_THE_END -> lt("Oxirat Vodiysi", "Долина Завершения", "Valley of the End")
        ArenaId.TRAINING_FIELD -> lt("Mashg‘ulot Maydoni", "Тренировочное поле", "Training Field")
        ArenaId.FOREST_ARENA -> lt("O‘rmon Arenasi", "Лесная арена", "Forest Arena")
        ArenaId.ROCKY_BATTLEFIELD -> lt("Qoyali Janggoh", "Скалистое поле", "Rocky Battlefield")
        ArenaId.HIDDEN_SAND -> lt("Qum Qishlog‘i Arenasi", "Арена Скрытого Песка", "Hidden Sand Arena")
        ArenaId.MOUNTAIN_BATTLEFIELD -> lt("Tog‘ Cho‘qqisi", "Горная вершина", "Mountain Battlefield")
    }
}

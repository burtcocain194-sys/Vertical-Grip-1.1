package com.example.engine3d

import android.opengl.GLES30
import com.example.model.ArchSide
import com.example.model.EnvironmentTheme
import kotlin.math.cos
import kotlin.math.sin

/**
 * Rich outdoor Pont d'Arc (Vallon-Pont-d'Arc, Ardèche, France) scenery renderer.
 *
 * Recreates the exact landmark setting from the reference photos:
 * - Crystal-clear emerald Ardèche river flowing straight THROUGH the open hollow limestone arch
 * - Sunlit rounded limestone pebble beaches on BOTH sides of the arch (kayak beach on SOUTH side!)
 * - Colorful kayaks lined up along the beach & gently gliding through the arch vault
 * - Dry rocky ledges right beneath the left & right climbing piers
 * - Dense Mediterranean holm oak, garrigue shrubs & bright green riverside willows blanketing
 *   the banks, flanking gorge cliffs, and spilling across the crest of Pont d'Arc
 * - Far sunlit limestone gorge cliffs & wooded hillside clearly visible straight through the arch!
 */
object EnvironmentRenderer {

    fun clearColorFor(theme: EnvironmentTheme, cragId: String = PontDarcGeometry.CRAG_ID) {
        val nature = RockPhotoStyles.natureForCragId(cragId)
        GLES30.glClearColor(nature.skyZenith.first, nature.skyZenith.second, nature.skyZenith.third, 1f)
    }

    fun isIndoor(theme: EnvironmentTheme): Boolean = false

    fun renderBackdrop(
        theme: EnvironmentTheme,
        elapsedMs: Long,
        worldWidth: Float,
        worldHeight: Float,
        archSide: ArchSide = ArchSide.SOUTH,
        drawBox: (pos: Vec3, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float, rough: Float) -> Unit,
        drawSphere: (pos: Vec3, radius: Float, r: Float, g: Float, b: Float, rough: Float) -> Unit,
        drawCyl: (a: Vec3, b: Vec3, radius: Float, r: Float, g: Float, blue: Float, rough: Float) -> Unit,
        drawMountains: () -> Unit,
        drawRockCliff: () -> Unit,
        drawPine: (pos: Vec3, scale: Float) -> Unit = { _, _ -> },
        drawCloud: (pos: Vec3, scale: Float) -> Unit = { _, _ -> },
        drawTriangulatedWall: (w: Float, h: Float, isLeadArena: Boolean) -> Unit = { _, _, _ -> },
        drawEllipsoid: (pos: Vec3, rx: Float, ry: Float, rz: Float, r: Float, g: Float, b: Float, rough: Float) -> Unit = { _, _, _, _, _, _, _, _ -> },
        drawCone: (pos: Vec3, rad: Float, height: Float, r: Float, g: Float, b: Float, rough: Float) -> Unit = { _, _, _, _, _, _, _ -> },
        textures: ProceduralTextureSet? = null,
        groundTexId: Int = 0,
        plantsTexId: Int = 0,
        limestoneTexId: Int = 0,
        bindWorldTex: (Int, Float, Float) -> Unit = { _, _, _ -> },
        bindNoTex: () -> Unit = {},
        cragId: String = PontDarcGeometry.CRAG_ID,
        setMaterialMode: (Float) -> Unit = {}
    ) {
        if (cragId == BalazucGeometry.CRAG_ID) {
            renderBalazucBackdrop(
                tSec = elapsedMs * 0.001f,
                worldWidth = worldWidth,
                drawBox = drawBox,
                drawSphere = drawSphere,
                drawCyl = drawCyl,
                drawMountains = drawMountains,
                drawRockCliff = drawRockCliff,
                drawCloud = drawCloud,
                drawEllipsoid = drawEllipsoid,
                drawCone = drawCone,
                textures = textures,
                groundTexId = groundTexId,
                plantsTexId = plantsTexId,
                limestoneTexId = limestoneTexId,
                bindWorldTex = bindWorldTex,
                bindNoTex = bindNoTex,
                setMaterialMode = setMaterialMode
            )
            return
        }

        val tSec = elapsedMs * 0.001f
        val archCx = PontDarcGeometry.archCenterX(archSide)
        val pTex = plantsTexId.takeIf { it != 0 } ?: textures?.parkGrass ?: 0
        val pebbleTex = groundTexId.takeIf { it != 0 } ?: textures?.outdoorGround ?: 0
        val rockTex = limestoneTexId.takeIf { it != 0 } ?: textures?.rockDetail ?: 0
        val woodTex = textures?.woodGrain ?: 0

        val isSouth = archSide == ArchSide.SOUTH

        // 1. Distant Ardèche gorge mountains & layered sunlit limestone hills (visible through the arch!)
        drawMountains()

        // 2. Emerald-turquoise Ardèche river flowing straight THROUGH the open hollow arch opening!
        bindNoTex()
        setMaterialMode(4f)
        // Main wide river ribbon passing continuously from z=+28 (foreground) through arch (z=-3) to z=-44 (gorge!)
        drawBox(Vec3(archCx, -0.24f, -8.0f), 32.0f, 0.14f, 76.0f, 0.10f, 0.42f, 0.34f, 0.08f)
        setMaterialMode(0f)

        // Subtle sunlit white ripple shimmer lines along shallow river edge
        val rippleDrift = sin(tSec * 1.4f) * 0.18f
        drawBox(Vec3(archCx - 4.1f + rippleDrift, -0.155f, 4.8f), 0.16f, 0.02f, 4.2f, 0.86f, 0.94f, 0.92f, 0.45f)
        drawBox(Vec3(archCx + 4.1f - rippleDrift, -0.155f, 5.2f), 0.16f, 0.02f, 4.0f, 0.86f, 0.94f, 0.92f, 0.45f)

        // 3. Curved Ardèche Pebble Beaches & Dry Rock Pier Terraces!
        if (pebbleTex != 0) bindWorldTex(pebbleTex, 0.56f, 0.92f)
        // Near-side foreground beach banks curving toward the water channel (leaves arch river 100% open!)
        if (isSouth) {
            // Wide iconic sunlit kayak pebble beach on the LEFT bank (matching aerial photo 000072663!)
            drawEllipsoid(Vec3(2.8f, -0.20f, 8.8f), 9.6f, 0.42f, 7.6f, 0.96f, 0.92f, 0.86f, 0.96f)
            // Smaller pebble bank / boulders on the right bank
            drawEllipsoid(Vec3(23.6f, -0.22f, 8.2f), 7.8f, 0.36f, 6.2f, 0.92f, 0.88f, 0.80f, 0.96f)
            // Far-side gravel beach seen right THROUGH the arch opening!
            drawEllipsoid(Vec3(archCx + 0.6f, -0.18f, -18.5f), 8.2f, 0.42f, 4.8f, 0.98f, 0.94f, 0.86f, 0.96f)
        } else {
            // NORTH side: rocky gorge shore on near banks; sunlit KAYAK BEACH visible THROUGH the arch!
            drawEllipsoid(Vec3(2.6f, -0.22f, 7.6f), 7.8f, 0.36f, 6.4f, 0.90f, 0.86f, 0.78f, 0.96f)
            drawEllipsoid(Vec3(23.4f, -0.20f, 8.4f), 8.6f, 0.40f, 6.8f, 0.92f, 0.88f, 0.80f, 0.96f)
            // Iconic sunlit kayak beach visible right THROUGH the arch opening!
            drawEllipsoid(Vec3(archCx + 1.8f, -0.16f, -17.5f), 9.4f, 0.46f, 5.8f, 0.98f, 0.95f, 0.88f, 0.96f)
        }

        // Solid dry stone & pebble belay ledges beneath the left & right climbing piers (keeps arch channel completely open!)
        if (rockTex != 0) bindWorldTex(rockTex, 0.38f, 0.72f)
        val leftEdgeX = if (isSouth) 4.2f else (worldWidth - 4.2f)
        val rightEdgeX = if (isSouth) 21.8f else (worldWidth - 21.8f)
        drawEllipsoid(Vec3(leftEdgeX, -0.16f, 1.35f), 4.6f, 0.34f, 2.2f, 0.86f, 0.83f, 0.76f, 0.94f)
        drawEllipsoid(Vec3(rightEdgeX, -0.16f, 1.35f), 4.8f, 0.34f, 2.2f, 0.86f, 0.83f, 0.76f, 0.94f)

        // Small weathered limestone boulders resting along the water edges
        val boulders = listOf(
            Triple(archCx - 5.1f, -0.02f, 2.5f) to Triple(0.92f, 0.48f, 0.74f),
            Triple(archCx + 5.2f, -0.04f, 2.3f) to Triple(1.05f, 0.56f, 0.82f),
            Triple(archCx - 6.8f, 0.04f, 4.6f) to Triple(0.68f, 0.36f, 0.56f),
            Triple(archCx + 7.4f, 0.02f, 4.9f) to Triple(0.84f, 0.42f, 0.64f),
            Triple(archCx - 4.4f, -0.08f, -10.8f) to Triple(0.95f, 0.52f, 0.80f),
            Triple(archCx + 4.8f, -0.06f, -11.2f) to Triple(1.12f, 0.60f, 0.86f)
        )
        for ((pos, sc) in boulders) {
            drawEllipsoid(Vec3(pos.first, pos.second, pos.third), sc.first, sc.second, sc.third, 0.82f, 0.80f, 0.74f, 0.95f)
        }

        // 4. Far Gorge Hillside & Sunlit Limestone Cliff Wall framed straight THROUGH the arch opening!
        // (Matches IMG_265cf71b, IMG_5a13b32d, 000072663, IMG_478d2aee, IMG_a64c42db!)
        if (pTex != 0) bindWorldTex(pTex, 0.24f, 0.92f)
        // Lush green wooded hillsides sloping gently toward the river behind the arch
        drawEllipsoid(Vec3(archCx - 11.5f, 4.8f, -26.5f), 11.8f, 8.6f, 7.2f, 0.62f, 0.78f, 0.48f, 0.96f)
        drawEllipsoid(Vec3(archCx + 10.8f, 4.2f, -27.5f), 11.2f, 8.0f, 7.0f, 0.60f, 0.76f, 0.46f, 0.96f)
        // Distinct lower green hillside visible right through the middle arch opening!
        drawEllipsoid(Vec3(archCx - 1.2f, 1.45f, -29.0f), 8.2f, 4.1f, 5.2f, 0.66f, 0.80f, 0.50f, 0.96f)
        // Sunlit pale limestone gorge cliff soaring above the wooded slope behind the arch
        if (rockTex != 0) bindWorldTex(rockTex, 0.22f, 0.86f)
        drawEllipsoid(Vec3(archCx + 3.4f, 6.2f, -34.0f), 10.5f, 7.4f, 4.5f, 0.94f, 0.92f, 0.88f, 0.94f)
        drawEllipsoid(Vec3(archCx - 12.2f, 8.5f, -14.5f), 8.2f, 10.2f, 5.8f, 0.90f, 0.89f, 0.85f, 0.94f)
        drawEllipsoid(Vec3(archCx + 13.8f, 9.2f, -13.5f), 8.8f, 11.0f, 6.2f, 0.88f, 0.87f, 0.84f, 0.94f)

        // Towering flanking canyon shoulders connecting straight off the left & right edges of Pont d'Arc
        drawEllipsoid(Vec3(-9.2f, 8.2f, -3.5f), 8.4f, 10.8f, 6.2f, 0.88f, 0.86f, 0.82f, 0.95f)
        drawEllipsoid(Vec3(worldWidth + 9.4f, 8.8f, -3.8f), 8.8f, 11.4f, 6.5f, 0.86f, 0.85f, 0.81f, 0.95f)

        // 5. Mediterranean Holm Oak, Garrigue Shrubs & Bright Green Riverside Willows
        renderArdecheVegetation(
            worldWidth = worldWidth,
            archSide = archSide,
            foliageTex = pTex,
            woodTex = woodTex,
            bindWorldTex = bindWorldTex,
            bindNoTex = bindNoTex,
            drawCyl = drawCyl,
            drawEllipsoid = drawEllipsoid,
            tSec = tSec
        )

        // 6. Colorful Kayaks parked on the pebble beach & gently paddling THROUGH the arch!
        bindNoTex()
        renderKayaks(archCx, isSouth, tSec, drawEllipsoid, drawCyl)

        // 7. Coiled orange rope & resting chalk bag near active pier base (subtle climbing ground detail)
        val ropeX = if (isSouth) 4.4f else 21.4f
        drawEllipsoid(Vec3(ropeX, 0.14f, 1.52f), 0.22f, 0.06f, 0.18f, 0.94f, 0.52f, 0.16f, 0.82f)
        drawEllipsoid(Vec3(ropeX + 0.34f, 0.22f, 1.44f), 0.15f, 0.19f, 0.12f, 0.22f, 0.44f, 0.62f, 0.88f)

        // 8. Hero 3D Pont d'Arc Limestone Arch Bridge + Soffit Tunnel
        drawRockCliff()
        bindNoTex()
    }

    private fun renderArdecheVegetation(
        worldWidth: Float,
        archSide: ArchSide,
        foliageTex: Int,
        woodTex: Int,
        bindWorldTex: (Int, Float, Float) -> Unit,
        bindNoTex: () -> Unit,
        drawCyl: (Vec3, Vec3, Float, Float, Float, Float, Float) -> Unit,
        drawEllipsoid: (Vec3, Float, Float, Float, Float, Float, Float, Float) -> Unit,
        tSec: Float
    ) {
        val archCx = PontDarcGeometry.archCenterX(archSide)
        val isSouth = archSide == ArchSide.SOUTH

        // A. Iconic compact dark-olive holm oak / garrigue bushes perched RIGHT ON THE ARCH CREST & LEDGES!
        if (foliageTex != 0) bindWorldTex(foliageTex, 0.68f, 0.96f)
        val crestXs = floatArrayOf(0.8f, 2.2f, 3.8f, 5.5f, 7.6f, 9.4f, 11.2f, 13.0f, 14.9f, 16.8f, 18.7f, 20.6f, 22.8f, 24.8f)
        for ((idx, x) in crestXs.withIndex()) {
            val cy = PontDarcGeometry.crestY(x, archSide) + 0.25f
            val sz = 0.72f + (idx % 3) * 0.28f
            val shade = 0.78f + (idx % 4) * 0.08f
            val sway = sin(tSec * 1.1f + x * 0.7f) * 0.03f
            drawEllipsoid(Vec3(x + sway, cy, -2.6f - (idx % 2) * 0.8f), sz * 1.38f, sz * 0.78f, sz * 1.12f, 0.62f * shade, 0.76f * shade, 0.44f * shade, 0.94f)
            drawEllipsoid(Vec3(x + 0.45f * sz + sway, cy + 0.34f * sz, -3.2f), sz * 0.92f, sz * 0.62f, sz * 0.84f, 0.70f * shade, 0.84f * shade, 0.48f * shade, 0.92f)
        }

        // B. Small clinging Mediterranean shrubs tucked directly into limestone wall ledges & pockets!
        val wallShrubs = listOf(
            Triple(2.4f, 10.6f, 0.56f),
            Triple(5.6f, 9.8f, 0.44f),
            Triple(6.4f, 11.6f, 0.52f),
            Triple(10.2f, 11.5f, 0.48f),
            Triple(15.2f, 10.9f, 0.46f),
            Triple(19.2f, 11.2f, 0.54f),
            Triple(23.2f, 8.8f, 0.62f),
            Triple(24.0f, 6.2f, 0.58f),
            Triple(1.4f, 6.4f, 0.52f),
            Triple(1.8f, 3.2f, 0.66f)
        )
        for ((cx, y, sc) in wallShrubs) {
            val wx = PontDarcGeometry.toCanonicalX(cx, archSide)
            if (PontDarcGeometry.isInsideArchHole(wx, y, archSide, 0.6f)) continue
            drawEllipsoid(Vec3(wx, y, 0.25f), sc * 1.18f, sc * 0.72f, sc * 0.72f, 0.58f, 0.72f, 0.42f, 0.94f)
        }

        // C. Lush riverside holm oak & bright sunlit willow trees framing BOTH riverbanks & far beach through the arch!
        val bankTrees = listOf(
            // Left foreground/midground framing grove
            Triple(-2.6f, -0.05f, 2.2f) to 1.85f,
            Triple(-5.4f, 0.12f, 0.8f) to 2.25f,
            Triple(-3.8f, 0.08f, -3.5f) to 2.15f,
            // Right foreground/midground lush willow & holm oak grove
            Triple(worldWidth + 2.4f, -0.05f, 2.5f) to 1.92f,
            Triple(worldWidth + 5.2f, 0.15f, 1.0f) to 2.32f,
            Triple(worldWidth + 3.6f, 0.05f, -3.8f) to 2.20f,
            // Far sunlit willow/poplar trees visible straight THROUGH the Pont d'Arc arch opening!
            Triple(archCx - 3.6f, -0.08f, -15.8f) to 1.65f,
            Triple(archCx - 1.4f, -0.08f, -19.2f) to 1.82f,
            Triple(archCx + 2.9f, -0.08f, -16.8f) to 1.72f,
            Triple(archCx + 4.8f, -0.04f, -14.2f) to 1.56f
        )

        for ((pos, sc) in bankTrees) {
            val base = Vec3(pos.first, pos.second, pos.third)
            if (woodTex != 0) bindWorldTex(woodTex, 0.90f, 0.72f)
            val trunkTop = base + Vec3(0.08f * sc, 2.15f * sc, -0.04f * sc)
            drawCyl(base, trunkTop, 0.15f * sc, 0.36f, 0.28f, 0.20f, 0.96f)
            drawCyl(base + Vec3(0f, 1.25f * sc, 0f), base + Vec3(-0.72f * sc, 1.95f * sc, 0.20f * sc), 0.06f * sc, 0.34f, 0.26f, 0.18f, 0.96f)
            drawCyl(base + Vec3(0f, 1.40f * sc, 0f), base + Vec3(0.76f * sc, 2.08f * sc, -0.18f * sc), 0.058f * sc, 0.34f, 0.26f, 0.18f, 0.96f)

            if (foliageTex != 0) bindWorldTex(foliageTex, 0.62f, 0.96f)
            val isFarWillow = pos.third < -12f
            val lr = if (isFarWillow) 0.78f else 0.56f
            val lg = if (isFarWillow) 0.94f else 0.76f
            val lb = if (isFarWillow) 0.48f else 0.42f
            val sway = sin(tSec * 1.25f + pos.first * 0.5f) * 0.04f * sc
            drawEllipsoid(base + Vec3(-0.62f * sc + sway, 2.18f * sc, 0.18f * sc), 1.05f * sc, 0.76f * sc, 0.94f * sc, lr * 0.88f, lg * 0.92f, lb * 0.86f, 0.94f)
            drawEllipsoid(base + Vec3(0.68f * sc + sway, 2.28f * sc, -0.14f * sc), 1.08f * sc, 0.80f * sc, 0.96f * sc, lr * 0.96f, lg * 1.00f, lb * 0.90f, 0.92f)
            drawEllipsoid(base + Vec3(0.04f * sc + sway, 2.78f * sc, 0.06f * sc), 1.24f * sc, 0.92f * sc, 1.12f * sc, lr * 1.06f, lg * 1.08f, lb * 0.98f, 0.90f)
        }
        // Subtle overhanging foreground branch accent on the left bank (echoes IMG_a64c42db)
        if (isSouth && foliageTex != 0) {
            bindWorldTex(foliageTex, 0.76f, 0.96f)
            drawEllipsoid(Vec3(-1.4f, 4.4f, 6.2f), 1.65f, 0.78f, 0.95f, 0.62f, 0.84f, 0.44f, 0.92f)
        }
        bindNoTex()
    }

    private fun renderKayaks(
        archCx: Float,
        isSouth: Boolean,
        tSec: Float,
        drawEllipsoid: (Vec3, Float, Float, Float, Float, Float, Float, Float) -> Unit,
        drawCyl: (Vec3, Vec3, Float, Float, Float, Float, Float) -> Unit
    ) {
        val kayakColors = listOf(
            Triple(0.92f, 0.24f, 0.14f), // Vivid red
            Triple(0.98f, 0.48f, 0.10f), // Bright orange
            Triple(0.96f, 0.82f, 0.14f), // Sunny yellow
            Triple(0.14f, 0.56f, 0.92f), // Azure blue
            Triple(0.32f, 0.82f, 0.28f), // Lime green
            Triple(0.10f, 0.78f, 0.76f)  // Turquoise
        )

        // Row of colorful kayaks parked neatly along the sunlit pebble beach (aerial photo 000072663!)
        val beachZ = if (isSouth) 7.4f else -15.6f
        val beachStartX = if (isSouth) 4.6f else (archCx - 1.6f)
        for (i in 0 until 7) {
            val col = kayakColors[i % kayakColors.size]
            val kx = beachStartX + i * 0.62f
            val kz = beachZ - (i % 2) * 0.35f + sin(i * 0.9f) * 0.25f
            drawEllipsoid(Vec3(kx, 0.16f, kz), 0.24f, 0.10f, 0.76f, col.first, col.second, col.third, 0.36f)
            // Dark cockpit recess
            drawEllipsoid(Vec3(kx, 0.22f, kz), 0.13f, 0.04f, 0.28f, 0.12f, 0.14f, 0.16f, 0.65f)
        }

        // Animated paddling kayaks gliding gently through the emerald Ardèche river & right under Pont d'Arc!
        val glide1 = ((tSec * 0.35f) % 24.0f) - 10.0f // drifts smoothly through the arch tunnel!
        val k1Pos = Vec3(archCx + sin(tSec * 0.45f) * 0.9f, -0.10f, 6.2f - glide1)
        drawEllipsoid(k1Pos, 0.26f, 0.11f, 0.88f, 0.95f, 0.30f, 0.14f, 0.32f)
        // Tiny kayaker silhouette + paddle
        drawEllipsoid(k1Pos + Vec3(0f, 0.26f, 0.02f), 0.12f, 0.20f, 0.10f, 0.18f, 0.42f, 0.68f, 0.78f)
        drawEllipsoid(k1Pos + Vec3(0f, 0.50f, 0.02f), 0.075f, 0.08f, 0.075f, 0.88f, 0.72f, 0.58f, 0.80f)
        val pTilt = sin(tSec * 3.0f) * 0.14f
        drawCyl(k1Pos + Vec3(-0.46f, 0.28f + pTilt, 0.02f), k1Pos + Vec3(0.46f, 0.28f - pTilt, 0.02f), 0.018f, 0.96f, 0.76f, 0.16f, 0.45f)

        // Second gentle kayak waiting near the sunny curve
        val k2Pos = Vec3(archCx + 2.3f + cos(tSec * 0.32f) * 0.5f, -0.10f, 4.4f + sin(tSec * 0.22f) * 2.2f)
        drawEllipsoid(k2Pos, 0.24f, 0.10f, 0.82f, 0.98f, 0.58f, 0.12f, 0.34f)
        drawEllipsoid(k2Pos + Vec3(0f, 0.24f, 0.0f), 0.11f, 0.18f, 0.10f, 0.84f, 0.22f, 0.24f, 0.80f)
        drawEllipsoid(k2Pos + Vec3(0f, 0.46f, 0.0f), 0.072f, 0.075f, 0.072f, 0.88f, 0.72f, 0.58f, 0.80f)
    }

    /**
     * Balazuc (Ardèche, France) south-wall setting:
     * - Sunlit pale limestone terrace & boulders at the foot of the climbing wall
     * - Small leafy Mediterranean oak / boxwood trees right along the sunny south wall foot
     *   casting cool dappled shade spots
     * - Emerald Ardèche river curving past the right flank of the crag
     * - Iconic multi-arch masonry stone bridge (Pont de Balazuc) spanning the river
     * - Tiered medieval cliffside village of Balazuc (ochre houses, terracotta roofs, rampart
     *   arches, Romanesque bell tower & donjon) clinging to the opposite limestone cliff
     * - Twin distant limestone pinnacles ("rochers") peeking above green holm-oak canopy
     */
    private fun renderBalazucBackdrop(
        tSec: Float,
        worldWidth: Float,
        drawBox: (Vec3, Float, Float, Float, Float, Float, Float, Float) -> Unit,
        drawSphere: (Vec3, Float, Float, Float, Float, Float) -> Unit,
        drawCyl: (Vec3, Vec3, Float, Float, Float, Float, Float) -> Unit,
        drawMountains: () -> Unit,
        drawRockCliff: () -> Unit,
        drawCloud: (Vec3, Float) -> Unit,
        drawEllipsoid: (Vec3, Float, Float, Float, Float, Float, Float, Float) -> Unit,
        drawCone: (Vec3, Float, Float, Float, Float, Float, Float) -> Unit,
        textures: ProceduralTextureSet?,
        groundTexId: Int,
        plantsTexId: Int,
        limestoneTexId: Int,
        bindWorldTex: (Int, Float, Float) -> Unit,
        bindNoTex: () -> Unit,
        setMaterialMode: (Float) -> Unit
    ) {
        val pTex = plantsTexId.takeIf { it != 0 } ?: textures?.parkGrass ?: 0
        val pebbleTex = groundTexId.takeIf { it != 0 } ?: textures?.outdoorGround ?: 0
        val rockTex = limestoneTexId.takeIf { it != 0 } ?: textures?.rockDetail ?: 0
        val woodTex = textures?.woodGrain ?: 0

        // 1. Distant Mediterranean limestone hills & skyline ridge
        drawMountains()

        // 2. Crisp bright summer cumulus puff drifting gently against deep cobalt sky
        bindNoTex()
        drawCloud(Vec3(35.0f + sin(tSec * 0.08f) * 1.4f, 22.8f, -38.0f), 2.35f)
        drawCloud(Vec3(12.0f + cos(tSec * 0.06f) * 1.2f, 24.5f, -44.0f), 1.65f)

        // 3. Dry sunlit pale limestone ground terrace along the south wall foot
        if (pebbleTex != 0) bindWorldTex(pebbleTex, 0.42f, 0.96f)
        drawBox(Vec3(10.5f, -0.30f, 8.2f), 38.0f, 0.36f, 24.0f, 0.95f, 0.92f, 0.85f, 0.97f)
        // Left sloped hillside ground anchoring the shaded oak approach path
        if (pTex != 0) bindWorldTex(pTex, 0.28f, 0.95f)
        drawEllipsoid(Vec3(-9.5f, 4.6f, -3.5f), 9.2f, 6.8f, 7.2f, 0.56f, 0.72f, 0.42f, 0.96f)

        // Scattered sun-bleached limestone boulders at the belay terrace
        if (rockTex != 0) bindWorldTex(rockTex, 0.45f, 0.84f)
        val terraceBoulders = listOf(
            Triple(-1.2f, 0.12f, 2.8f) to Triple(1.15f, 0.58f, 0.88f),
            Triple(3.6f, 0.06f, 3.6f) to Triple(0.72f, 0.38f, 0.60f),
            Triple(9.8f, 0.02f, 4.2f) to Triple(0.64f, 0.32f, 0.52f),
            Triple(14.8f, 0.08f, 3.9f) to Triple(0.86f, 0.44f, 0.66f),
            Triple(22.2f, 0.10f, 2.6f) to Triple(1.02f, 0.52f, 0.78f),
            Triple(25.4f, 0.04f, 4.8f) to Triple(0.95f, 0.46f, 0.72f)
        )
        for ((pos, sc) in terraceBoulders) {
            drawEllipsoid(Vec3(pos.first, pos.second, pos.third), sc.first, sc.second, sc.third, 0.92f, 0.89f, 0.82f, 0.95f)
        }

        // 4. Emerald Ardèche river sweeping around the right flank of the crag (clearly visible right beside wall!)
        bindNoTex()
        setMaterialMode(4f)
        drawBox(Vec3(39.0f, -0.34f, -8.5f), 28.0f, 0.16f, 72.0f, 0.10f, 0.44f, 0.37f, 0.08f)
        setMaterialMode(0f)

        // Subtle sunlit ripple highlights near bridge piers & shoreline
        val ripple = sin(tSec * 1.4f) * 0.16f
        drawBox(Vec3(29.8f + ripple, -0.24f, -4.2f), 0.18f, 0.02f, 4.4f, 0.88f, 0.95f, 0.93f, 0.45f)
        drawBox(Vec3(36.2f - ripple, -0.24f, -15.5f), 0.16f, 0.02f, 4.0f, 0.88f, 0.95f, 0.93f, 0.45f)

        // Gravel pebble riverbank edging beneath the right crag shoulder & opposite village cliff
        if (pebbleTex != 0) bindWorldTex(pebbleTex, 0.50f, 0.95f)
        drawEllipsoid(Vec3(27.2f, -0.24f, 1.5f), 4.6f, 0.32f, 14.5f, 0.94f, 0.90f, 0.82f, 0.96f)
        drawEllipsoid(Vec3(48.8f, -0.24f, -14.0f), 6.2f, 0.38f, 16.0f, 0.92f, 0.88f, 0.80f, 0.96f)

        // 5. Historic multi-arch Pont de Balazuc stone bridge spanning across the emerald river
        renderBalazucBridge(rockTex, bindWorldTex, bindNoTex, drawBox, drawEllipsoid)

        // 6. Iconic medieval cliffside village of Balazuc perched on the opposite stratified limestone cliff!
        renderBalazucVillage(rockTex, pTex, bindWorldTex, bindNoTex, drawBox, drawEllipsoid, drawCone)

        // 7. Distant twin limestone pinnacles ("rochers") rising above dark green holm-oak canopy (Photo 8!)
        if (pTex != 0) bindWorldTex(pTex, 0.25f, 0.95f)
        drawEllipsoid(Vec3(52.5f, 3.8f, -14.5f), 8.2f, 5.2f, 6.8f, 0.42f, 0.58f, 0.34f, 0.96f)
        drawEllipsoid(Vec3(56.0f, 4.6f, -20.0f), 7.8f, 5.8f, 6.5f, 0.38f, 0.54f, 0.32f, 0.96f)
        if (rockTex != 0) bindWorldTex(rockTex, 0.32f, 0.84f)
        // Left jagged rock pinnacle
        drawBox(Vec3(51.8f, 8.8f, -15.5f), 2.8f, 4.6f, 2.2f, 0.86f, 0.84f, 0.78f, 0.95f)
        drawCone(Vec3(51.8f, 11.1f, -15.5f), 1.6f, 2.2f, 0.88f, 0.86f, 0.80f, 0.95f)
        // Taller companion rock pinnacle
        drawBox(Vec3(55.4f, 10.1f, -18.2f), 2.4f, 6.2f, 2.0f, 0.90f, 0.87f, 0.81f, 0.94f)
        drawCone(Vec3(55.4f, 13.2f, -18.2f), 1.35f, 2.5f, 0.92f, 0.89f, 0.82f, 0.94f)

        // 8. Shade trees right at the foot of the sunny south wall, wall ledge shrubs & crest oaks
        renderBalazucVegetation(
            worldWidth = worldWidth,
            foliageTex = pTex,
            woodTex = woodTex,
            bindWorldTex = bindWorldTex,
            bindNoTex = bindNoTex,
            drawCyl = drawCyl,
            drawEllipsoid = drawEllipsoid,
            tSec = tSec
        )

        // Coiled climbing rope & chalk bag resting in the dappled oak shade near route start
        bindNoTex()
        drawEllipsoid(Vec3(5.6f, 0.08f, 1.85f), 0.24f, 0.06f, 0.19f, 0.20f, 0.56f, 0.88f, 0.82f)
        drawEllipsoid(Vec3(5.96f, 0.16f, 1.78f), 0.15f, 0.19f, 0.12f, 0.86f, 0.42f, 0.22f, 0.88f)
        // Resting daypack leaning against a shaded boulder
        drawSphere(Vec3(19.3f, 0.26f, 2.35f), 0.26f, 0.28f, 0.40f, 0.34f, 0.92f)

        // 9. Hero 3D solid Balazuc sunlit south-wall limestone cliff
        drawRockCliff()
        bindNoTex()
    }

    private fun renderBalazucBridge(
        rockTex: Int,
        bindWorldTex: (Int, Float, Float) -> Unit,
        bindNoTex: () -> Unit,
        drawBox: (Vec3, Float, Float, Float, Float, Float, Float, Float) -> Unit,
        drawEllipsoid: (Vec3, Float, Float, Float, Float, Float, Float, Float) -> Unit
    ) {
        val bridgeZ = -9.5f
        val bridgeStartX = 25.5f
        val bridgeEndX = 48.5f
        val bridgeMidX = (bridgeStartX + bridgeEndX) * 0.5f
        val span = bridgeEndX - bridgeStartX

        // Warm pale cream-ochre Ardèche masonry stone bridge deck & low parapet walls
        if (rockTex != 0) bindWorldTex(rockTex, 0.36f, 0.86f)
        // Continuous roadway slab
        drawBox(Vec3(bridgeMidX, 3.85f, bridgeZ), span + 2.0f, 0.72f, 2.65f, 0.92f, 0.86f, 0.76f, 0.94f)
        // Left & right stone parapets catching bright summer sun
        drawBox(Vec3(bridgeMidX, 4.44f, bridgeZ + 1.18f), span + 2.0f, 0.48f, 0.26f, 0.96f, 0.90f, 0.80f, 0.93f)
        drawBox(Vec3(bridgeMidX, 4.44f, bridgeZ - 1.18f), span + 2.0f, 0.48f, 0.26f, 0.90f, 0.84f, 0.74f, 0.93f)

        // Approach stone abutments anchoring cleanly into both riverbanks
        drawBox(Vec3(bridgeStartX - 0.6f, 1.85f, bridgeZ), 3.2f, 4.2f, 3.2f, 0.88f, 0.82f, 0.72f, 0.95f)
        drawBox(Vec3(bridgeEndX + 0.6f, 1.85f, bridgeZ), 3.2f, 4.2f, 3.2f, 0.88f, 0.82f, 0.72f, 0.95f)

        // 5 stout masonry piers with triangular cutwaters plunging into the emerald river
        val pierCount = 4
        for (i in 0 until pierCount) {
            val px = bridgeStartX + 4.4f + i * 4.75f
            drawBox(Vec3(px, 1.65f, bridgeZ), 1.32f, 4.1f, 2.75f, 0.86f, 0.80f, 0.70f, 0.95f)
            // Downstream/upstream pointed cutwater nose
            drawEllipsoid(Vec3(px, 0.65f, bridgeZ + 1.48f), 0.68f, 1.65f, 0.56f, 0.84f, 0.78f, 0.68f, 0.95f)
            drawEllipsoid(Vec3(px, 0.65f, bridgeZ - 1.48f), 0.68f, 1.65f, 0.56f, 0.78f, 0.72f, 0.62f, 0.95f)
        }

        // Curved masonry spandrel fill + cool dark shadow under each of the 5 vaulted arches
        bindNoTex()
        for (i in 0..pierCount) {
            val archX = bridgeStartX + 2.05f + i * 4.75f
            // Shadowed underside vault opening (clearly readable as multi-arch bridge against water!)
            drawEllipsoid(Vec3(archX, 2.48f, bridgeZ + 0.05f), 1.62f, 1.15f, 1.16f, 0.16f, 0.22f, 0.24f, 0.96f)
        }
        // Subtle sunlit cream arch voussoir rim accents facing camera (+Z)
        if (rockTex != 0) bindWorldTex(rockTex, 0.48f, 0.88f)
        for (i in 0..pierCount) {
            val archX = bridgeStartX + 2.05f + i * 4.75f
            drawBox(Vec3(archX, 3.45f, bridgeZ + 1.24f), 3.4f, 0.26f, 0.22f, 0.96f, 0.90f, 0.80f, 0.92f)
        }
        bindNoTex()
    }

    private fun renderBalazucVillage(
        rockTex: Int,
        foliageTex: Int,
        bindWorldTex: (Int, Float, Float) -> Unit,
        bindNoTex: () -> Unit,
        drawBox: (Vec3, Float, Float, Float, Float, Float, Float, Float) -> Unit,
        drawEllipsoid: (Vec3, Float, Float, Float, Float, Float, Float, Float) -> Unit,
        drawCone: (Vec3, Float, Float, Float, Float, Float, Float) -> Unit
    ) {
        // 1. Massive stratified limestone cliff pedestal directly across the river supporting Balazuc village!
        if (rockTex != 0) bindWorldTex(rockTex, 0.22f, 0.88f)
        drawBox(Vec3(41.5f, 3.8f, -26.5f), 26.0f, 8.6f, 10.5f, 0.90f, 0.86f, 0.78f, 0.95f)
        drawEllipsoid(Vec3(31.8f, 4.2f, -24.5f), 6.2f, 5.2f, 5.6f, 0.88f, 0.84f, 0.76f, 0.95f)
        drawEllipsoid(Vec3(50.8f, 4.6f, -25.2f), 6.8f, 5.6f, 5.8f, 0.86f, 0.82f, 0.75f, 0.95f)
        // Stratified sunlit horizontal ledge band wrapping the village cliff face
        drawBox(Vec3(41.5f, 7.65f, -21.2f), 23.0f, 0.72f, 1.4f, 0.96f, 0.91f, 0.82f, 0.93f)

        // Lush dark Mediterranean shrubs clinging below the village ramparts
        if (foliageTex != 0) bindWorldTex(foliageTex, 0.42f, 0.95f)
        val cliffGreens = listOf(
            Triple(29.8f, 2.2f, -20.5f) to 2.2f,
            Triple(34.2f, 1.8f, -20.0f) to 1.9f,
            Triple(39.4f, 2.4f, -20.4f) to 2.1f,
            Triple(44.8f, 1.9f, -20.1f) to 2.3f,
            Triple(49.2f, 2.5f, -20.8f) to 2.4f
        )
        for ((pos, sc) in cliffGreens) {
            drawEllipsoid(Vec3(pos.first, pos.second, pos.third), sc * 1.25f, sc * 0.82f, sc * 0.95f, 0.46f, 0.64f, 0.36f, 0.95f)
        }

        // 2. Arched stone rampart & retaining wall clinging directly into the cliff brow
        if (rockTex != 0) bindWorldTex(rockTex, 0.40f, 0.90f)
        drawBox(Vec3(41.2f, 8.7f, -21.4f), 20.5f, 1.6f, 1.2f, 0.90f, 0.82f, 0.69f, 0.94f)
        bindNoTex()
        for (i in 0 until 6) {
            val ax = 33.4f + i * 3.1f
            drawEllipsoid(Vec3(ax, 8.35f, -20.78f), 0.78f, 0.68f, 0.16f, 0.24f, 0.21f, 0.19f, 0.96f)
        }

        // 3. Tiered medieval golden-ochre stone houses with warm terracotta red-brown tiled roofs!
        data class House(val x: Float, val y: Float, val z: Float, val w: Float, val h: Float, val d: Float, val shade: Float)
        val houses = listOf(
            // Lower rampart tier
            House(32.0f, 10.6f, -22.2f, 2.4f, 2.6f, 2.2f, 0.96f),
            House(34.6f, 10.9f, -21.9f, 2.6f, 3.1f, 2.4f, 1.02f),
            House(37.5f, 10.5f, -22.1f, 2.8f, 2.5f, 2.2f, 0.92f),
            House(40.4f, 11.2f, -22.0f, 2.5f, 3.6f, 2.3f, 0.98f),
            House(43.2f, 10.8f, -22.1f, 2.9f, 2.9f, 2.4f, 1.04f),
            House(46.2f, 10.6f, -22.0f, 2.4f, 2.6f, 2.2f, 0.94f),
            House(49.0f, 10.9f, -22.5f, 2.7f, 3.2f, 2.4f, 0.98f),
            // Upper stepped village tier
            House(33.4f, 12.6f, -24.4f, 2.5f, 2.9f, 2.4f, 1.00f),
            House(36.3f, 13.0f, -24.7f, 2.8f, 3.4f, 2.5f, 0.95f),
            House(42.2f, 13.1f, -24.5f, 2.7f, 3.3f, 2.4f, 1.02f),
            House(45.3f, 12.7f, -24.6f, 2.8f, 2.9f, 2.3f, 0.92f),
            House(48.1f, 12.9f, -24.9f, 2.4f, 3.0f, 2.2f, 0.97f)
        )
        for (h in houses) {
            // Golden-ochre limestone walls
            drawBox(Vec3(h.x, h.y, h.z), h.w, h.h, h.d, 0.91f * h.shade, 0.81f * h.shade, 0.65f * h.shade, 0.94f)
            // Warm terracotta red-brown pitched tiled roof
            drawBox(Vec3(h.x, h.y + h.h * 0.5f + 0.24f, h.z), h.w + 0.28f, 0.48f, h.d + 0.26f, 0.72f * h.shade, 0.36f * h.shade, 0.24f * h.shade, 0.92f)
            // Tiny dark arched village window recesses facing the valley (+Z)
            drawBox(Vec3(h.x - h.w * 0.22f, h.y + h.h * 0.16f, h.z + h.d * 0.5f + 0.03f), 0.28f, 0.42f, 0.08f, 0.16f, 0.15f, 0.16f, 0.90f)
            drawBox(Vec3(h.x + h.w * 0.22f, h.y + h.h * 0.16f, h.z + h.d * 0.5f + 0.03f), 0.28f, 0.42f, 0.08f, 0.16f, 0.15f, 0.16f, 0.90f)
            if (h.h > 2.8f) {
                drawBox(Vec3(h.x, h.y - h.h * 0.18f, h.z + h.d * 0.5f + 0.03f), 0.30f, 0.40f, 0.08f, 0.18f, 0.16f, 0.16f, 0.90f)
            }
        }

        // 4. Iconic Square Romanesque Church Bell Tower (Clocher) & Castle Donjon crowning Balazuc!
        // Main bell tower
        drawBox(Vec3(39.4f, 14.5f, -24.4f), 2.35f, 6.2f, 2.35f, 0.94f, 0.85f, 0.69f, 0.93f)
        // Twin dark Romanesque belfry openings
        drawBox(Vec3(39.0f, 16.45f, -23.19f), 0.36f, 0.72f, 0.08f, 0.14f, 0.13f, 0.15f, 0.92f)
        drawBox(Vec3(39.8f, 16.45f, -23.19f), 0.36f, 0.72f, 0.08f, 0.14f, 0.13f, 0.15f, 0.92f)
        // Steep terracotta pyramid spire
        drawCone(Vec3(39.4f, 17.6f, -24.4f), 1.65f, 1.95f, 0.68f, 0.34f, 0.22f, 0.90f)

        // Companion medieval castle donjon tower on the eastern cliff flank
        drawBox(Vec3(45.9f, 14.2f, -23.6f), 2.05f, 4.9f, 2.05f, 0.88f, 0.79f, 0.64f, 0.94f)
        drawBox(Vec3(45.9f, 16.78f, -23.6f), 2.30f, 0.38f, 2.30f, 0.66f, 0.35f, 0.24f, 0.92f)
    }

    private fun renderBalazucVegetation(
        worldWidth: Float,
        foliageTex: Int,
        woodTex: Int,
        bindWorldTex: (Int, Float, Float) -> Unit,
        bindNoTex: () -> Unit,
        drawCyl: (Vec3, Vec3, Float, Float, Float, Float, Float) -> Unit,
        drawEllipsoid: (Vec3, Float, Float, Float, Float, Float, Float, Float) -> Unit,
        tSec: Float
    ) {
        // A. Iconic small leafy oak / pubescent oak trees RIGHT AT THE FOOT OF THE SUNNY SOUTH WALL
        // providing cool dappled shade spots while leaving climbing sightlines open!
        val footTrees = listOf(
            Triple(-1.8f, -0.05f, 2.2f) to 1.55f,
            Triple(1.7f, -0.05f, 2.05f) to 1.38f,
            Triple(6.4f, -0.05f, 2.75f) to 1.24f,
            Triple(19.9f, -0.05f, 2.55f) to 1.32f,
            Triple(23.5f, -0.05f, 2.15f) to 1.48f,
            Triple(worldWidth + 1.0f, -0.08f, 3.8f) to 1.62f,
            // Riparian green trees lining the far riverbank across from the climbing wall
            Triple(49.5f, -0.10f, -5.0f) to 1.95f,
            Triple(51.8f, -0.08f, -11.5f) to 2.10f
        )

        // Subtle cool dappled shade discs beneath each south-wall foot tree!
        bindNoTex()
        for ((pos, sc) in footTrees) {
            if (pos.first < 28f) {
                drawEllipsoid(
                    Vec3(pos.first - 0.15f, -0.115f, pos.third + 0.12f),
                    1.65f * sc, 0.02f, 1.45f * sc,
                    0.34f, 0.36f, 0.34f, 0.99f
                )
            }
        }

        for ((pos, sc) in footTrees) {
            val base = Vec3(pos.first, pos.second, pos.third)
            if (woodTex != 0) bindWorldTex(woodTex, 0.92f, 0.72f)
            val leanX = if (pos.first < 12f) 0.22f * sc else -0.18f * sc
            val trunkTop = base + Vec3(leanX, 1.95f * sc, 0.05f * sc)
            drawCyl(base, trunkTop, 0.13f * sc, 0.38f, 0.30f, 0.22f, 0.96f)
            drawCyl(base + Vec3(leanX * 0.45f, 1.15f * sc, 0f), base + Vec3(-0.78f * sc, 1.88f * sc, 0.22f * sc), 0.055f * sc, 0.36f, 0.28f, 0.20f, 0.96f)
            drawCyl(base + Vec3(leanX * 0.55f, 1.28f * sc, 0f), base + Vec3(0.74f * sc, 1.96f * sc, -0.16f * sc), 0.052f * sc, 0.36f, 0.28f, 0.20f, 0.96f)

            if (foliageTex != 0) bindWorldTex(foliageTex, 0.65f, 0.95f)
            val sway = sin(tSec * 1.18f + pos.first * 0.55f) * 0.035f * sc
            // Sun-kissed bright Mediterranean olive-green crown layers
            drawEllipsoid(base + Vec3(-0.58f * sc + sway, 2.02f * sc, 0.16f * sc), 0.96f * sc, 0.68f * sc, 0.88f * sc, 0.48f, 0.68f, 0.34f, 0.93f)
            drawEllipsoid(base + Vec3(0.62f * sc + sway, 2.12f * sc, -0.12f * sc), 1.02f * sc, 0.72f * sc, 0.90f * sc, 0.58f, 0.78f, 0.38f, 0.91f)
            drawEllipsoid(base + Vec3(0.06f * sc + sway, 2.58f * sc, 0.04f * sc), 1.16f * sc, 0.82f * sc, 1.04f * sc, 0.68f, 0.86f, 0.44f, 0.89f)
        }

        // B. Mediterranean holm oak & garrigue tufts spilling across Balazuc's jagged limestone crest!
        if (foliageTex != 0) bindWorldTex(foliageTex, 0.68f, 0.96f)
        val crestXs = floatArrayOf(0.5f, 2.4f, 4.5f, 6.8f, 9.2f, 11.4f, 14.5f, 16.6f, 18.8f, 21.4f, 23.8f)
        for ((idx, x) in crestXs.withIndex()) {
            val cy = BalazucGeometry.crestY(x) + 0.22f
            val sz = 0.68f + (idx % 3) * 0.24f
            val shade = 0.76f + (idx % 4) * 0.07f
            val sway = sin(tSec * 1.1f + x * 0.6f) * 0.025f
            drawEllipsoid(Vec3(x + sway, cy, -2.1f - (idx % 2) * 0.6f), sz * 1.32f, sz * 0.74f, sz * 1.05f, 0.52f * shade, 0.70f * shade, 0.36f * shade, 0.94f)
            drawEllipsoid(Vec3(x + 0.42f * sz + sway, cy + 0.28f * sz, -2.7f), sz * 0.88f, sz * 0.58f, sz * 0.78f, 0.62f * shade, 0.80f * shade, 0.42f * shade, 0.92f)
        }

        // C. Small gnarled boxwood/oak tufts clinging directly to wall ledges & fracture cracks (Photos 2, 3, 6, 7!)
        val ledgeShrubs = listOf(
            Triple(1.2f, 7.6f, 0.48f),
            Triple(4.8f, 11.8f, 0.44f),
            Triple(9.6f, 12.6f, 0.42f),
            Triple(12.2f, 8.9f, 0.38f),
            Triple(19.8f, 10.6f, 0.46f),
            Triple(23.6f, 6.2f, 0.52f)
        )
        for ((lx, ly, sc) in ledgeShrubs) {
            drawEllipsoid(Vec3(lx, ly, 0.22f), sc * 1.15f, sc * 0.68f, sc * 0.68f, 0.50f, 0.68f, 0.34f, 0.93f)
        }
        bindNoTex()
    }
}

package com.rousev.steamify.api

import com.rousev.steamify.Bindings
import com.rousev.steamify.Steamify
import net.minecraft.client.gui.screens.Screen
import java.util.concurrent.CopyOnWriteArrayList
import java.util.function.BooleanSupplier

/**
 * For addons. Call from the render thread. Inputs are SDL gamepad button ids, plus [LT] and [RT] for the triggers.
 */
object SteamifyApi {
    const val LT = Bindings.LT
    const val RT = Bindings.RT

    private val lookBlockers = CopyOnWriteArrayList<BooleanSupplier>()
    private val gameplayBlockers = CopyOnWriteArrayList<BooleanSupplier>()
    private val drivers = CopyOnWriteArrayList<ScreenDriver>()

    /** A controller is connected and being held or was just used. */
    @JvmStatic
    fun isControllerInUse(): Boolean = Steamify.controllerInHand()

    @JvmStatic
    fun isDown(input: Int): Boolean = Steamify.held(input)

    /** x and y from -1 to 1, down positive, after the deadzone. */
    @JvmStatic
    fun stick(right: Boolean): FloatArray = Steamify.stickPosition(right)

    /** Where the thumb is on a trackpad, x and y from -1 to 1, down positive. Null while it's not touched. */
    @JvmStatic
    fun pad(right: Boolean): FloatArray? = Steamify.padPosition(right)

    /** While any of these say true, the controller doesn't turn the camera. */
    @JvmStatic
    fun blockLook(blocked: BooleanSupplier) {
        lookBlockers += blocked
    }

    /** While any of these say true in game, the controller doesn't play: no moving, looking or binds but pause. */
    @JvmStatic
    fun blockGameplay(blocked: BooleanSupplier) {
        gameplayBlockers += blocked
    }

    @JvmStatic
    fun addScreenDriver(driver: ScreenDriver) {
        drivers += driver
    }

    internal fun gameplayBlocked() = gameplayBlockers.any { it.asBoolean }

    internal fun lookBlocked() = gameplayBlocked() || lookBlockers.any { it.asBoolean }

    internal fun driver(screen: Screen): ScreenDriver? = drivers.firstOrNull { it.drives(screen) }
}

/**
 * Takes the menu buttons on screens that navigate their own way. Every method returns whether it used the press;
 * when it didn't, Steamify handles it as usual.
 */
interface ScreenDriver {
    fun drives(screen: Screen): Boolean

    /** D-pad or left stick. */
    fun move(screen: Screen, direction: Direction): Boolean

    /** A, after the d-pad moved focus. With the cursor, A clicks instead. */
    fun activate(screen: Screen): Boolean

    /** B or Start. */
    fun back(screen: Screen): Boolean

    /** X, Y, the bumpers, the stick clicks or View. */
    fun press(screen: Screen, button: Int): Boolean

    enum class Direction { UP, DOWN, LEFT, RIGHT }
}

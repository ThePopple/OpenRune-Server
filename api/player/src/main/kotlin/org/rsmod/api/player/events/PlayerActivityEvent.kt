package org.rsmod.api.player.events

import dev.openrune.types.ItemServerType
import org.rsmod.events.UnboundEvent
import org.rsmod.game.entity.Player
import org.rsmod.game.entity.player.PlayerEvent

/** An action that no skilling, item or combat event reports. */
public enum class PlayerActivity {
    Haircut,

    /** Amount: planks made. */
    SawmillPlanks,
    MillFlour,
    RakeFlowerPatch,

    /** Amount: jugs that fermented successfully. */
    FermentWine,

    /** Amount: the star's size. */
    MineStar,

    /** Obj: the nest's reward. */
    SearchBirdNest,

    /** Amount: prayer points restored. */
    AltarRecharge,
    BossPet,
    SkillingPet,
    FillMediumStash,
    FillHardStash,

    /** Amount: yards thrown. */
    ShotPut,
    GiveThurgoPie,

    /** Amount: buckets of sand ground. */
    GrindSandstone,

    /** Amount: minnows given. */
    TradeMinnows,

    /** Obj: the first reward. */
    OpenFrozenCache,

    /** Amount: jugs blessed. */
    BlessSunfireWine,
    CraftDaeyaltRune,
    CreateColossalPouch,
    WitnessGemstoneCrabBurrow,
    OpenMoonChest,
    FailPickpocket,

    /** Obj: the fish. */
    BarehandCatch,

    /** Obj: one of the chest's items, published for each. */
    LootThievingChest,
    DrinkBirdBath,
    FullyChargeEtherBracelet,
    SellSilk,

    /** Amount: sheets sold. */
    SellIronSheets,

    /** Amount: mole claws traded. */
    TradeMoleClaws,
    BuyJacksFishingRod,
    DissectSacredEel,
    CrushCalcifiedDeposit,
    MilkBuffalo,
    ShearAlpaca,
    DepositWithPeer,
    BrimstailEssenceTeleport,
    ReceiveArnoldGift,
    FeedLongramble,
}

/** The player finished [activity]; published once its effect is applied. */
public data class PlayerActivityEvent(
    override val player: Player,
    public val activity: PlayerActivity,
    public val amount: Int = 1,
    public val obj: ItemServerType? = null,
) : UnboundEvent, PlayerEvent

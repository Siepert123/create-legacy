# This file explains how to add new kinetic TE directly in a mod

> NOTE: It is not a full detailed guide. It just outlines steps and files you would need to change. At least this is what I (@WolodiaM) needed to do to create Mystical Mechanics Converter block.
> Also, this note is specifically about blocks which are responsible for kinetic network interactions.

1. You need to create block in `create/block/`. It can extend any of `BlockKitetic*Base`.
    1. It need to implement `getRotationAxis` to get axis of rotation, `hasShaftTowards` answers whether block can interact with kinetic network (KN later) on this side. Probably you would need to add `breakBlock` and notify TE there. And you would need `createNewTileEntity` where you would return new instance of your TE.
       > NOTE: You should probably use `Utils.setBlockTESafe` to set `BlockState` properties to not break your TE.
    2. Now you need to register block in `create.init.BlockInit`. Create `public static final` to hold your block (or `public static` for blocks which may need to be registered optionally). I (@WolodiaM) used `public static Optional<Block>` for optionally registered blocks (used for compat with other mods). Just look how other blocks are registered and this step should be simple.
2. You need to add TileEntity (TE later) which will actually implement bulk of your logic.
    1. Extend one of `TileEntityKinetic*Base` in a class in `create/tileentity/`.
    2. There are few special function:
        * `getRenderAxis` - your rotation axis.
        * `tick` - do something to setup how you use kinetic energy. You can use `this.getSpeed()` to check how much speed you has.
        * If you have extended `TileEntityKineticGeneratorBase` - `getGeneratedSpeed` specify how much speed is generated.
    3. Register it. This is done in proxies. `create.proxy.CommonProxy` should register TE (look how it is done there). `create.proxy.ClientProxy` should register TE and optionally TileEntity Special Rendering (TESR later). This is done via `registerTESR` function, which despite its name registers both TE (first argument) and TESR (third argument).
    4. Then  you need to register stress in `create.event.CreateLegacyEventHandler` in `registerStressValues`. Here you either register stress value for consumers or capacity value for producers.
       > NOTE: These values would be multiplied by actual speed, so they are sort of a base values in `a*RPM` equation, which is used to calculate actual stress or capacity.
3. Optionally add TESR in `create/tesr/`, extend `TESRKineticBase` parametrized by your TE. Nothing really special here, just write your `render`, but there are some helpers to draw shafts, half-shafts (from some side to a middle of a block, useful for one-sided shaft), cogs and some generic helpers for scaling, rotating and spinning modesl. Also, you would need to override simpler `rneder` callback, with just 3 arguments, as base class does some setup in actual `render` callback.
4. As for any minecraft block - add blockstates.json, model.json all necessary textures, do same for an item. Add translation strings.
5. If you done all of this you probably get a basic block+TE which can interact with kinetic network and does not break it.

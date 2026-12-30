package de.joh.dmnr.datagen;

import com.mna.api.blocks.WizardLabBlock;
import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.block.TransposerBlock;
import de.joh.dmnr.common.init.BlockInit;
import de.joh.dmnr.compat.ae2.AE2Init;
import de.joh.dmnr.compat.create.CreateInit;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.client.model.generators.loaders.CompositeModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

/**
 * Every block gets a single variant with the model of the same name, except the Rift Emitter: it is a table of the
 * M&A wizard lab and changes its model with the neighbouring tables, and the Transposer: glowing overlays show its
 * content.
 * <br> Most blocks are not rendered by their model (block entity renderers, Flywheel), so the model only provides
 * the particle texture.
 * @author Joh0210
 */
public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, DragonMagicAndRelics.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        riftEmitter();
        transposer();
        soulSpawner();
        cubeAll(AE2Init.ALTAR_INTERFACE.get());
        engineModel(CreateInit.ARCANE_ENGINE, ResourceLocation.fromNamespaceAndPath("mna", "block/artifice/decoration/transmuted_silver_block"));
        engineModel(CreateInit.BRIMSTONE_ENGINE, mcLoc("block/gilded_blackstone"));
        models().getBuilder(CreateInit.SPECTRAL_MOTOR.getId().getPath())
                .texture("particle", ResourceLocation.fromNamespaceAndPath("mna", "block/material/spectral/conjures"));

        DataGenerators.blockEntries()
                .filter(block -> !registeredBlocks.containsKey(block.get()))
                .forEach(block -> simpleBlock(block.get(), models().getExistingFile(block.getId())));
    }

    /**
     * The model of the block holds the decoration (bowl, cloth, bottle); the table below it is one of the desks of
     * M&A, like for the Altar of Arcana: on its own, connected to the left, to the right or to both sides.
     * The vortex and the content of the bottle are rendered by the RiftEmitterRenderer.
     */
    private void riftEmitter() {
        String folder = "block/" + BlockInit.RIFT_EMITTER.getId().getPath();
        ModelFile decoration = models().getBuilder(BlockInit.RIFT_EMITTER.getId().getPath())
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("particle", ResourceLocation.fromNamespaceAndPath("mna", "block/artifice/wizard_lab/inscription_table"))
                .customLoader(CompositeModelBuilder::begin)
                .child("deco", models().nested().parent(models().getExistingFile(modLoc(folder + "/deco"))))
                .child("bottle", models().nested().parent(models().getExistingFile(modLoc(folder + "/bottle"))))
                .end();

        MultiPartBlockStateBuilder builder = getMultipartBuilder(BlockInit.RIFT_EMITTER.get());
        for (Direction facing : HorizontalDirectionalBlock.FACING.getPossibleValues()) {
            int rotation = ((int) facing.toYRot() + 180) % 360;
            builder.part().modelFile(decoration).rotationY(rotation).addModel()
                    .condition(HorizontalDirectionalBlock.FACING, facing).end();

            for (boolean left : new boolean[]{false, true}) {
                for (boolean right : new boolean[]{false, true}) {
                    String table = left ? (right ? "table_center" : "table_left") : (right ? "table_right" : "table_single");
                    builder.part().modelFile(models().getExistingFile(modLoc(folder + "/" + table))).rotationY(rotation).addModel()
                            .condition(HorizontalDirectionalBlock.FACING, facing)
                            .condition(WizardLabBlock.LEFT, left)
                            .condition(WizardLabBlock.RIGHT, right)
                            .end();
                }
            }
        }
    }

    /**
     * The base cube shows the unlit seal and channel; the glowing parts are full bright overlays on top of it:
     * the seal and the channel while a bound rune is inserted, the points of the Ritual Focus (one per tier).
     * The model of the same name, and so the item, is the base cube.
     */
    private void transposer() {
        String name = BlockInit.TRANSPOSER.getId().getPath();
        String folder = "block/" + name + "/";
        ModelFile base = models().cubeBottomTop(name, modLoc(folder + "side"), modLoc(folder + "bottom"), modLoc(folder + "top"))
                .renderType("cutout");
        ModelFile glow = glowOverlay(name + "_glow", modLoc(folder + "side_glow"), modLoc(folder + "top_glow"));

        MultiPartBlockStateBuilder builder = getMultipartBuilder(BlockInit.TRANSPOSER.get());
        builder.part().modelFile(base).addModel().end();
        builder.part().modelFile(glow).addModel().condition(TransposerBlock.LINKED, true).end();
        for (int focus = 1; focus <= 3; focus++) {
            ModelFile points = glowOverlay(name + "_focus_" + focus, modLoc(folder + "side_focus_" + focus), null);
            builder.part().modelFile(points).addModel().condition(TransposerBlock.FOCUS, focus).end();
        }
    }

    /**
     * A stone frame around the cage of the vanilla spawner, which is visible through the holes in the textures of the
     * sides and the top. The bottom is closed.
     */
    private void soulSpawner() {
        String name = BlockInit.SOUL_SPAWNER.getId().getPath();
        String folder = "block/" + name + "/";
        BlockModelBuilder model = models().withExistingParent(name, mcLoc("block/block"))
                .renderType("cutout")
                .texture("particle", modLoc(folder + "side"))
                .texture("side", modLoc(folder + "side"))
                .texture("top", modLoc(folder + "top"))
                .texture("bottom", modLoc(folder + "bottom"))
                .texture("cage", mcLoc("block/spawner"));

        // The surface of the frame
        ModelBuilder<BlockModelBuilder>.ElementBuilder surface = model.element().from(0, 0, 0).to(16, 16, 16);
        surface.face(Direction.UP).texture("#top").cullface(Direction.UP).end();
        surface.face(Direction.DOWN).texture("#bottom").cullface(Direction.DOWN).end();
        Direction.Plane.HORIZONTAL.forEach(side -> surface.face(side).texture("#side").cullface(side).end());

        // The faces of its beams that point inwards, they give the frame its depth
        model.element().from(0, 0, 0).to(16, 3, 16).face(Direction.UP).texture("#bottom").end();
        for (int x : new int[]{0, 14}) {
            for (int z : new int[]{0, 14}) {
                ModelBuilder<BlockModelBuilder>.ElementBuilder post = model.element().from(x, 3, z).to(x + 2, 14, z + 2);
                post.face(x == 0 ? Direction.EAST : Direction.WEST).texture("#side").end();
                post.face(z == 0 ? Direction.SOUTH : Direction.NORTH).texture("#side").end();
            }
        }
        frameBeam(model, 0, 0, 16, 2, Direction.SOUTH);
        frameBeam(model, 0, 14, 16, 16, Direction.NORTH);
        frameBeam(model, 0, 2, 2, 14, Direction.EAST);
        frameBeam(model, 14, 2, 16, 14, Direction.WEST);

        // The cage with its back sides, like cube_all_inner_faces but one pixel smaller
        ModelBuilder<BlockModelBuilder>.ElementBuilder cage = model.element().from(1, 1, 1).to(15, 15, 15);
        ModelBuilder<BlockModelBuilder>.ElementBuilder cageInside = model.element().from(14.998F, 1.002F, 1.002F).to(1.002F, 14.998F, 14.998F);
        for (Direction direction : Direction.values()) {
            cage.face(direction).uvs(1, 1, 15, 15).texture("#cage").cullface(direction).end();
            cageInside.face(direction).uvs(15, 1, 1, 15).texture("#cage").end();
        }
    }

    // Upper beam of the frame, only the faces that are visible through the holes
    private static void frameBeam(BlockModelBuilder model, int fromX, int fromZ, int toX, int toZ, Direction inside) {
        ModelBuilder<BlockModelBuilder>.ElementBuilder beam = model.element().from(fromX, 14, fromZ).to(toX, 16, toZ);
        beam.face(Direction.DOWN).texture("#bottom").end();
        beam.face(inside).texture("#side").end();
    }

    /**
     * Full bright cube on the sides (and the top, if given) without shading. It is a cutout like the base cube and
     * comes after it in the multipart blockstate, so it is drawn over it, like the overlay of the grass block.
     */
    private ModelFile glowOverlay(String name, ResourceLocation side, @Nullable ResourceLocation top) {
        BlockModelBuilder model = models().getBuilder(name).renderType("cutout")
                .texture("side", side)
                .texture("particle", side);
        ModelBuilder<BlockModelBuilder>.ElementBuilder element = model.element().from(0, 0, 0).to(16, 16, 16).shade(false);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            glowFace(element, direction, "#side");
        }
        if (top != null) {
            model.texture("top", top);
            glowFace(element, Direction.UP, "#top");
        }
        return model;
    }

    // The model builder only writes the light of the faces (forge_data), not the one of the element
    private static void glowFace(ModelBuilder<BlockModelBuilder>.ElementBuilder element, Direction direction, String texture) {
        element.face(direction).texture(texture).cullface(direction).emissivity(15, 15).ao(false).end();
    }

    // EngineModel (Create integration) renders the hand-made children separately
    private void engineModel(DeferredHolder<Block, ? extends Block> engine, ResourceLocation particle) {
        String folder = "block/" + engine.getId().getPath();
        models().getBuilder(engine.getId().getPath())
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("particle", particle)
                .customLoader(CompositeModelBuilder::begin)
                .child("rotor", models().nested().parent(models().getExistingFile(modLoc(folder + "/rotor"))))
                .child("crystal", models().nested().parent(models().getExistingFile(modLoc(folder + "/crystal"))))
                .end();
    }
}

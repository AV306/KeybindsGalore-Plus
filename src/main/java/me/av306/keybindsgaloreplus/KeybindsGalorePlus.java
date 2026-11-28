package me.av306.keybindsgaloreplus;

import java.io.IOException;
import java.net.URI;

import me.av306.liteconfig.ConfigManager;

import org.jetbrains.annotations.NotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.blaze3d.platform.InputConstants;

import me.av306.keybindsgaloreplus.customdata.DataManager;
import me.av306.keybindsgaloreplus.render.KeybindSelectorElementRenderer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class KeybindsGalorePlus implements ClientModInitializer
{
    public static ConfigManager CONFIG_MANAGER;
    public static DataManager customDataManager;

    public static final String MODID = "keybindsgaloreplus";
    public static final Logger LOGGER = LoggerFactory.getLogger( MODID );

    private static KeyMapping CONFIG_RELOAD_KEYBIND;
    // The final translation key will be "key.category.keybindsgaloreplus.keybinds"
    private static final KeyMapping.Category MOD_KEYBIND_CATEGORY
            = KeyMapping.Category.register( Identifier.fromNamespaceAndPath( MODID, "keybinds" ) );

    public static ChatFormatting ERROR_FORMATTING = ChatFormatting.RED;

    @Override
    public void onInitializeClient()
    {
        LOGGER.info( "KeybindsGalore Plus initialising..." );

        // Check for old configuration file and migrate
        Configurations.Migrations.migrateConfigFileUnderOldName();

        // Initialise ConfigManager and load config file
        CONFIG_MANAGER = new ConfigManager(
            FabricLoader.getInstance().getConfigDir().resolve( "keybindsgaloreplus.properties" ),
            Configurations.class,
            null
        );

        KeybindsGalorePlus.LOGGER.info( "Loading configuration file..." );
        reloadConfigurations( Minecraft.getInstance() );

        // Perform GLFW keycode migration
        Configurations.Migrations.migrateGLFWKeyCodesInConfigFile();
        try
        {
            CONFIG_MANAGER.serialiseConfigurationsCompletely();
        }
        catch ( IOException e )
        {
            KeybindsGalorePlus.LOGGER.error( "IOException while saving config file after keycode migration: {}", e.getMessage() );
            KeybindsGalorePlus.LOGGER.error( "Your config file may be broken! Please check IGNORED_KEYS_LIST." );
        }

        // There's no good, easy way to enable DEBUG level, so I'm just going to cram a bunch of if statements around
        LOGGER.info( "Debug mode: {}", Configurations.DEBUG );

        // (debug) Print all config fields
        if ( Configurations.DEBUG )
        {
            CONFIG_MANAGER.printAllConfigs();
        }

        // Initialise custom data manager and read data file
        customDataManager = new DataManager(
                FabricLoader.getInstance().getConfigDir(),
                "keybindsgaloreplus_customdata.data"
        );

        // Set config reload key
        CONFIG_RELOAD_KEYBIND = KeyMappingHelper.registerKeyMapping( new KeyMapping(
                    "key.keybindsgaloreplus.reloadconfigs",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.UNKNOWN.getValue(),
                MOD_KEYBIND_CATEGORY
        ) );

        // Bind action to config reload key
        ClientTickEvents.END_CLIENT_TICK.register( client ->
        {
            // Every tick, decrement all click-hold cooldowns
            KeybindManager.clickHoldKeysCooldowns.replaceAll( ((key, cooldown) ->
            {
                if ( cooldown > 0 ) return cooldown - 1;
                else return cooldown;
            } ) );

            // Handle configuration reload keybind
            while ( CONFIG_RELOAD_KEYBIND.consumeClick() )
            {
                reloadConfigurations( client );
                reloadCustomData( client );

                if ( Configurations.DEBUG )
                {
                    client.player.sendSystemMessage( Component.translatable( "text.keybindsgaloreplus.debugmode.enabled" ) );
                    // Log all config fields in debug mode
                    CONFIG_MANAGER.printAllConfigs();
                }
            }
        } );

        // Register commands
        ClientCommandRegistrationCallback.EVENT.register( (dispatcher, registryAccess) ->
        {
            dispatcher.register(
                ClientCommands.literal( MODID )
                        .executes( context -> 
                        {
                            // Fancy version text :D
                            var metadata = FabricLoader.getInstance().getModContainer( MODID )
                                    .orElseThrow().getMetadata();
                            String versionString = metadata.getVersion().getFriendlyString();

                            // FIXME: sendFeedback vs displayMessage?
                            context.getSource().sendFeedback( Component.translatable( "text.keybindsgaloreplus.command.main.title" )
                                    .withStyle( ChatFormatting.GOLD, ChatFormatting.BOLD ) );
                            context.getSource().sendFeedback( Component.translatable( "text.keybindsgaloreplus.command.main.version", versionString )
                                    .withStyle( ChatFormatting.GRAY, ChatFormatting.ITALIC ) );
                            context.getSource().sendFeedback( Component.translatable( "text.keybindsgaloreplus.command.main.debug", Configurations.DEBUG )
                                    .withStyle( ChatFormatting.GRAY, ChatFormatting.ITALIC ) );
                            return 1;
                        } )
                        .then( ClientCommands.literal( "reload_configs" )
                                .executes( context ->
                                {
                                    reloadConfigurations( context.getSource().getClient() );
                                    reloadCustomData( context.getSource().getClient() );
                                    return 1;
                                } )
                        )
                        //.build()
            );
        } );

        // Register our fancy circle renderer
        PictureInPictureRendererRegistry.register(
                ctx -> new KeybindSelectorElementRenderer() );
    }

    private void reloadCustomData( @NotNull Minecraft client )
    {
        customDataManager.readDataFile();
        if ( customDataManager.hasCustomData )
        {
            LOGGER.info( "Successfully loaded custom keybind data!" );
            if ( client.player != null ) client.player.sendSystemMessage( Component.translatable( "text.keybindsgaloreplus.customdata.found" ) );
        }
    }

    private void reloadConfigurations( @NotNull Minecraft client )
    {
        try
        {
            // FIXME: liteconfig needs to also return the number of errors for this method
            if ( CONFIG_MANAGER.deserialiseConfigurationFileOrElseCreateNew() )
            {
                LOGGER.info( "Created new configuration file with default values." );
                if ( client.player != null ) client.player.sendSystemMessage(
                        Component.translatable( "text.keybindsgaloreplus.configurations.load.created_new" ) );
            }
            else
            {
                LOGGER.info( "Successfully loaded configuration file!" );
                if ( client.player != null ) client.player.sendSystemMessage(
                       Component.translatable( "text.keybindsgaloreplus.configurations.load.success" ) );
            }
        }
        catch ( IOException e )
        {
            LOGGER.error( "IOException while loading configuration file: {}", e.getLocalizedMessage() );
            LOGGER.warn( "Will use default configuration values." );

            if ( client.player != null ) client.player.sendSystemMessage(
                    Component.translatable( "text.keybindsgaloreplus.configurations.load.fail.ioexception" )
                            .withStyle( ERROR_FORMATTING )
                            .append( Component.literal( e.getLocalizedMessage() ) )
            );
        }
    }


    public static void debugLog( String message )
    {
        if ( Configurations.DEBUG ) LOGGER.info( message );
    }

    public static void debugLog( String message, Object... objects )
    {
        if ( Configurations.DEBUG ) LOGGER.info( message, objects );
    }

    public static Component createHyperlinkText( URI url )
    {
        return Component.literal( url.toString() )
                .withStyle( ChatFormatting.YELLOW )
                .withStyle( style -> style.withClickEvent( new ClickEvent.OpenUrl( url ) ) );
    }
}

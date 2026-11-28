package me.av306.keybindsgaloreplus;

import me.av306.liteconfig.annotations.ConfigComment;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@ConfigComment( "Quick rundown of data types:" )
@ConfigComment( "- float: \"floating-point\" number, can have decimal places. Use a period as the decimal separator, please, e.g. 3.14" )
@ConfigComment( "- int: \"integers\", whole numbers (no decimals)" )
@ConfigComment( "       Can also represent a color, in which case you can use hex notation:" )
@ConfigComment( "       0x(RR)(GG)(BB) e.g. 0xEED202 for #EED202 (not case sensitive!)" )
@ConfigComment( "       (Advanced users may notice that integers have space for an alpha component. This is ignored, and replaced by PIE_MENU_ALPHA.)" )
@ConfigComment( "- boolean: true/false" )
@ConfigComment( "- hexadecimal (color): \"short\" value (0-255) represented by TWO hexadecimal (base-16) numbers., e.g. 0xFF" )
public class Configurations
{
    @ConfigComment( "Debug mode -- enable this when reproducing your bug; disable normally" )
    public static boolean DEBUG = false;
    
    
    // Performance
    
    @ConfigComment( "" )
    @ConfigComment( "" )
    @ConfigComment( "#######################" )
    @ConfigComment( "# Performance options #" )
    @ConfigComment( "#######################" )
    @ConfigComment( "" )
    @ConfigComment( "!!! NOTE: This option was removed in 1.4.0 !!!" )
    @ConfigComment( "lazy_conflict_check=true" )
    @ConfigComment( "" )
    @ConfigComment( "How many vertices/facets the pie menu circle should have in total (int)" )
    @ConfigComment( "I picked 60 for default because it's divisible by many possible sector numbers and gives reasonable results for others" )
    @ConfigComment( "   Increase if the pie menu looks too jagged, e.g. on large, high-resolution displays" )
    @ConfigComment( "   Can *technically* help performance, but probably not much unless your hardware is VERY slow" )
    public static int CIRCLE_VERTICES = 60;
    
    @ConfigComment( "If transparency should be enabled for the pie menu (boolean)" )
    @ConfigComment( "Can slightly increase performance by avoiding blend calculations" )
    public static boolean PIE_MENU_BLEND = true;
    
    @ConfigComment( "Whether there should be a darkened background on the pie menu screen (boolean)" )
    @ConfigComment( "May have a decent impact on performance, because of post-processing" )
    public static boolean DARKENED_BACKGROUND = true;
    
    @ConfigComment( "Whether the background of the pie menu screen should be blurred (boolean)" )
    @ConfigComment( "May have a decent impact on performance, because of post-processing" )
    public static boolean BLUR_BACKGROUND = true;
    
    @ConfigComment( "Draw label texts with shadow (boolean)" )
    @ConfigComment( "Disabling this can increase performance in some cases" )
    public static boolean LABEL_TEXT_SHADOW = false;
    
    
    // Behaviour
    
    @ConfigComment( "" )
    @ConfigComment( "" )
    @ConfigComment( "#####################" )
    @ConfigComment( "# Behaviour options #" )
    @ConfigComment( "#####################" )
    @ConfigComment( "" )
    @ConfigComment( "Cooldown (in ticks) for click-hold keys before they start repeating (int, 20 ticks = ~1 second)" )
    public static int CLICK_HOLD_REPEAT_COOLDOWN = 20;

    @ConfigComment( "Attack workaround (boolean)" )
    @ConfigComment( "Makes Attack/Break work properly in the pie menu" )
    @ConfigComment( "(messes with the attack cooldown; may cause problems, e.g. with anti-cheat)" )
    @ConfigComment( "(IMPORTANT) Leave this as \"true\" if you're using EpicFight!" )
    public static boolean ENABLE_ATTACK_WORKAROUND = true;

    @ConfigComment( "Keys that should not open a pie menu (list of translation keys)" )
    @ConfigComment( "Keys follow the format \"key.<keyboard OR mouse>.<key name>\", with a period (.) where spaces in the name might go." )
    @ConfigComment( "Examples:" )
    @ConfigComment( "- \"A\": key.keyboard.a" )
    @ConfigComment( "- Tab: key.keyboard.tab" )
    @ConfigComment( "- Left click: key.mouse.0" )
    @ConfigComment( "- Left shift: key.keyboard.left.shift" )
    @ConfigComment( "Defaults to WASD + Left Shift" )
    @ConfigComment( "NOTE: These values are now strings, not numbers!" )
    public static List<String> IGNORED_KEYS = new ArrayList<>( Arrays.asList(
            "key.keyboard.w",
            "key.keyboard.a",
            "key.keyboard.s",
            "key.keyboard.d",
            "key.keyboard.left.shift" )
    );

    @ConfigComment( "Makes the mod ignore all keys except those in \"ignored_keys\"")
    public static boolean INVERT_IGNORED_KEYS_LIST = false;


    // Pie menu customisation

    @ConfigComment( "" )
    @ConfigComment( "" )
    @ConfigComment( "##########################" )
    @ConfigComment( "# Pie menu customisation #" )
    @ConfigComment( "##########################" )
    @ConfigComment( "" )
    @ConfigComment( "How much the selected sector should expand by (float)" )
    public static float EXPANSION_FACTOR_WHEN_SELECTED = 1.15f;

    @ConfigComment( "Minimum amount of space to leave around the pie menu (int, pixels)" )
    public static int PIE_MENU_MARGIN = 0;
    
    @ConfigComment( "Offset of the pie menu labels relative to the menu edge (int, scaled screen units)" )
    public static int LABEL_TEXT_INSET = 6;

    @ConfigComment( "Scale of the pie menu relative to the screen (float)" )
    public static float PIE_MENU_SCALE = 0.6f;
    
    @ConfigComment( "Scale of the pie menu's cancel zone relative to the screen (float)" )
    public static float CANCEL_ZONE_SCALE = 0.25f;

    @ConfigComment( "Color of the pie menu (ARGB int)" )
    public static int PIE_MENU_COLOR = 0x00404040; // ARGB
    
    @ConfigComment( "Color of the selected sector of the pie menu (RGB int)" )
    public static int PIE_MENU_SELECT_COLOR = 0x00FFFFFF;

    @ConfigComment( "Color of the clicked sector of the pie menu (RGB int)" )
    public static int PIE_MENU_HIGHLIGHT_COLOR = 0x00EED202;

    @ConfigComment( "Color of alternate sectors of the pie menu (RGB int)" )
    public static int PIE_MENU_COLOR_LIGHTEN_FACTOR = 0x191919;

    @ConfigComment( "Transparency of the pie menu (short, 0-255)" )
    public static short PIE_MENU_ALPHA = 0x90;

    @ConfigComment( "Gradient coloring for the pie menu sectors (boolean)" )
    public static boolean SECTOR_GRADATION = true;

    @ConfigComment( "Enable animation when opening the pie menu (boolean)" )
    public static boolean ANIMATE_PIE_MENU = true;

    public static class Migrations
    {
        public static void migrateConfigFileUnderOldName()
        {
            if ( Files.exists( FabricLoader.getInstance().getConfigDir().resolve( "keybindsgaloreplus_config.properties" ) ) )
            {
                KeybindsGalorePlus.LOGGER.info( "Found old config file; will migrate it to the new format." );
                try
                {
                    Path oldConfigPath = FabricLoader.getInstance().getConfigDir().resolve( "keybindsgaloreplus_config.properties" );
                    Path newConfigPath = FabricLoader.getInstance().getConfigDir().resolve( "keybindsgaloreplus.properties" );

                    var lines = Files.readAllLines( oldConfigPath );

                    for ( int i = 0; i < lines.size(); i++ )
                    {
                        String line = lines.get( i );

                        if ( !line.startsWith( "#" ) && line.contains( "=" ) )
                        {
                            String[] parts = line.split( "=", 2 );
                            if ( parts.length == 2 )
                            {
                                String newLine = parts[0].toUpperCase() + "=" + parts[1];
                                KeybindsGalorePlus.LOGGER.info( "Migrating config entry: {} -> {}", line, newLine );
                                lines.set( i, newLine );
                            }
                            else
                            {
                                KeybindsGalorePlus.LOGGER.warn( "Skipping invalid config line during migration: {}", line );
                            }
                        }
                    }

                    Files.write( newConfigPath, lines );
                    Files.delete( oldConfigPath );

                    KeybindsGalorePlus.LOGGER.info( "Successfully migrated old configuration file!" );
                }
                catch ( IOException e )
                {
                    KeybindsGalorePlus.LOGGER.warn( "Failed to migrate old configuration file: {}", e.getLocalizedMessage() );
                }
            }
        }

        // In 26.3, GLFW seems to have been replaced by SDL, so the keycodes are now different.
        // The InputConstants values match SDL scancodes, so we'll just stick to InputCnstants

        /**
         * AFTER the config file has been parsed, check if the IGNORED_KEYS field needs to be migrated, indicated
         * by the field containing strings of numbers.
         * <p>
         * Map these numbers to InputConstants field names, replace the values in IGNORED_KEYS, and save the config file.
         */
        public static void migrateGLFWKeyCodesInConfigFile()
        {
            KeybindsGalorePlus.LOGGER.info( "asdfgeht" );
            // WARNING: long code block
            final Map<Integer, String> GLFW_KEYCODES_TO_MINECRAFT_NAMES = Map.<Integer, String>ofEntries(
                    Map.entry( -1, "key.keyboard.unknown" ),
                    Map.entry( 0, "key.mouse.left" ),
                    Map.entry( 1, "key.mouse.right" ),
                    Map.entry( 2, "key.mouse.middle" ),
                    Map.entry( 3, "key.mouse.4" ),
                    Map.entry( 4, "key.mouse.5" ),
                    Map.entry( 5, "key.mouse.6" ),
                    Map.entry( 6, "key.mouse.7" ),
                    Map.entry( 7, "key.mouse.8" ),
                    Map.entry( 32, "key.keyboard.space" ),
                    Map.entry( 39, "key.keyboard.apostrophe" ),
                    Map.entry( 44, "key.keyboard.comma" ),
                    Map.entry( 45, "key.keyboard.minus" ),
                    Map.entry( 46, "key.keyboard.period" ),
                    Map.entry( 47, "key.keyboard.slash" ),
                    Map.entry( 48, "key.keyboard.0" ),
                    Map.entry( 49, "key.keyboard.1" ),
                    Map.entry( 50, "key.keyboard.2" ),
                    Map.entry( 51, "key.keyboard.3" ),
                    Map.entry( 52, "key.keyboard.4" ),
                    Map.entry( 53, "key.keyboard.5" ),
                    Map.entry( 54, "key.keyboard.6" ),
                    Map.entry( 55, "key.keyboard.7" ),
                    Map.entry( 56, "key.keyboard.8" ),
                    Map.entry( 57, "key.keyboard.9" ),
                    Map.entry( 59, "key.keyboard.semicolon" ),
                    Map.entry( 61, "key.keyboard.equal" ),
                    Map.entry( 65, "key.keyboard.a" ),
                    Map.entry( 66, "key.keyboard.b" ),
                    Map.entry( 67, "key.keyboard.c" ),
                    Map.entry( 68, "key.keyboard.d" ),
                    Map.entry( 69, "key.keyboard.e" ),
                    Map.entry( 70, "key.keyboard.f" ),
                    Map.entry( 71, "key.keyboard.g" ),
                    Map.entry( 72, "key.keyboard.h" ),
                    Map.entry( 73, "key.keyboard.i" ),
                    Map.entry( 74, "key.keyboard.j" ),
                    Map.entry( 75, "key.keyboard.k" ),
                    Map.entry( 76, "key.keyboard.l" ),
                    Map.entry( 77, "key.keyboard.m" ),
                    Map.entry( 78, "key.keyboard.n" ),
                    Map.entry( 79, "key.keyboard.o" ),
                    Map.entry( 80, "key.keyboard.p" ),
                    Map.entry( 81, "key.keyboard.q" ),
                    Map.entry( 82, "key.keyboard.r" ),
                    Map.entry( 83, "key.keyboard.s" ),
                    Map.entry( 84, "key.keyboard.t" ),
                    Map.entry( 85, "key.keyboard.u" ),
                    Map.entry( 86, "key.keyboard.v" ),
                    Map.entry( 87, "key.keyboard.w" ),
                    Map.entry( 88, "key.keyboard.x" ),
                    Map.entry( 89, "key.keyboard.y" ),
                    Map.entry( 90, "key.keyboard.z" ),
                    Map.entry( 91, "key.keyboard.left.bracket" ),
                    Map.entry( 92, "key.keyboard.backslash" ),
                    Map.entry( 93, "key.keyboard.right.bracket" ),
                    Map.entry( 96, "key.keyboard.grave.accent" ),
                    Map.entry( 161, "key.keyboard.world.1" ),
                    Map.entry( 162, "key.keyboard.world.2" ),
                    Map.entry( 256, "key.keyboard.escape" ),
                    Map.entry( 257, "key.keyboard.enter" ),
                    Map.entry( 258, "key.keyboard.tab" ),
                    Map.entry( 259, "key.keyboard.backspace" ),
                    Map.entry( 260, "key.keyboard.insert" ),
                    Map.entry( 261, "key.keyboard.delete" ),
                    Map.entry( 262, "key.keyboard.right" ),
                    Map.entry( 263, "key.keyboard.left" ),
                    Map.entry( 264, "key.keyboard.down" ),
                    Map.entry( 265, "key.keyboard.up" ),
                    Map.entry( 266, "key.keyboard.page.up" ),
                    Map.entry( 267, "key.keyboard.page.down" ),
                    Map.entry( 268, "key.keyboard.home" ),
                    Map.entry( 269, "key.keyboard.end" ),
                    Map.entry( 280, "key.keyboard.caps.lock" ),
                    Map.entry( 281, "key.keyboard.scroll.lock" ),
                    Map.entry( 282, "key.keyboard.num.lock" ),
                    Map.entry( 283, "key.keyboard.print.screen" ),
                    Map.entry( 284, "key.keyboard.pause" ),
                    Map.entry( 290, "key.keyboard.f1" ),
                    Map.entry( 291, "key.keyboard.f2" ),
                    Map.entry( 292, "key.keyboard.f3" ),
                    Map.entry( 293, "key.keyboard.f4" ),
                    Map.entry( 294, "key.keyboard.f5" ),
                    Map.entry( 295, "key.keyboard.f6" ),
                    Map.entry( 296, "key.keyboard.f7" ),
                    Map.entry( 297, "key.keyboard.f8" ),
                    Map.entry( 298, "key.keyboard.f9" ),
                    Map.entry( 299, "key.keyboard.f10" ),
                    Map.entry( 300, "key.keyboard.f11" ),
                    Map.entry( 301, "key.keyboard.f12" ),
                    Map.entry( 302, "key.keyboard.f13" ),
                    Map.entry( 303, "key.keyboard.f14" ),
                    Map.entry( 304, "key.keyboard.f15" ),
                    Map.entry( 305, "key.keyboard.f16" ),
                    Map.entry( 306, "key.keyboard.f17" ),
                    Map.entry( 307, "key.keyboard.f18" ),
                    Map.entry( 308, "key.keyboard.f19" ),
                    Map.entry( 309, "key.keyboard.f20" ),
                    Map.entry( 310, "key.keyboard.f21" ),
                    Map.entry( 311, "key.keyboard.f22" ),
                    Map.entry( 312, "key.keyboard.f23" ),
                    Map.entry( 313, "key.keyboard.f24" ),
                    Map.entry( 320, "key.keyboard.keypad.0" ),
                    Map.entry( 321, "key.keyboard.keypad.1" ),
                    Map.entry( 322, "key.keyboard.keypad.2" ),
                    Map.entry( 323, "key.keyboard.keypad.3" ),
                    Map.entry( 324, "key.keyboard.keypad.4" ),
                    Map.entry( 325, "key.keyboard.keypad.5" ),
                    Map.entry( 326, "key.keyboard.keypad.6" ),
                    Map.entry( 327, "key.keyboard.keypad.7" ),
                    Map.entry( 328, "key.keyboard.keypad.8" ),
                    Map.entry( 329, "key.keyboard.keypad.9" ),
                    Map.entry( 330, "key.keyboard.keypad.period" ),
                    Map.entry( 331, "key.keyboard.keypad.divide" ),
                    Map.entry( 332, "key.keyboard.keypad.multiply" ),
                    Map.entry( 333, "key.keyboard.keypad.subtract" ),
                    Map.entry( 334, "key.keyboard.keypad.add" ),
                    Map.entry( 335, "key.keyboard.keypad.enter" ),
                    Map.entry( 336, "key.keyboard.keypad.equal" ),
                    Map.entry( 340, "key.keyboard.left.shift" ),
                    Map.entry( 341, "key.keyboard.left.control" ),
                    Map.entry( 342, "key.keyboard.left.alt" ),
                    Map.entry( 343, "key.keyboard.left.win" ),
                    Map.entry( 344, "key.keyboard.right.shift" ),
                    Map.entry( 345, "key.keyboard.right.control" ),
                    Map.entry( 346, "key.keyboard.right.alt" ),
                    Map.entry( 347, "key.keyboard.right.win" ),
                    Map.entry( 348, "key.keyboard.menu ")
            );

            IGNORED_KEYS = IGNORED_KEYS.parallelStream().map( originalKeyCode ->
            {
                KeybindsGalorePlus.LOGGER.info( originalKeyCode );
                if ( originalKeyCode.matches( "\\d+" ) )
                {
                    // This is probably a legacy GLFW keycode
                    String newName = GLFW_KEYCODES_TO_MINECRAFT_NAMES.getOrDefault(
                            Integer.parseInt( originalKeyCode ), "key.keyboard.unknown" );
                    KeybindsGalorePlus.debugLog( "Replaced GLFW keycode {} with {}", originalKeyCode, newName );
                    return newName;
                }
                else return originalKeyCode;
            } ).toList();
        }
    }
}

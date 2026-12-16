package dev.mitowlock.item;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FastColor;

public enum FlowAppearance {
    AWAKENED_GENIUS("awakened_genius_flow", "ᴀᴡᴀᴋᴇɴᴇᴅ ɢᴇɴɪᴜs",
            0xD41CE6, 0xFF4BA9, 0xFFB2EF, 0xEE69FF, 0xFF79A9),
    DESTRUCTIVE_IMPULSES("destructive_impulses_flow", "ᴅᴇsᴛʀᴜᴄᴛɪᴠᴇ ɪᴍᴘᴜʟsᴇs",
            0x2066E5, 0x18F3E3, 0x82AFFF, 0x51F4FF, 0xB0FFF0),
    CROW("crow_flow", "ᴄʀᴏᴡ",
            0x5A22CB, 0xAE42F1, 0xAA8DFF, 0xC459F0, 0xE1A7FF),
    BEE_FREESTYLE("bee_freestyle_flow", "ʙᴇᴇ ғʀᴇᴇsᴛʏʟᴇ",
            0xF37A11, 0xFFE72F, 0xFFAE50, 0xFFE743, 0xFFF199),
    LIGHTNING("lightning_flow", "ʟɪɢʜᴛɴɪɴɢ",
            0x7820FF, 0xFE18D7, 0xA983FF, 0xFA67F9, 0xFFC0F6),
    EMPEROR("emperor_flow", "ᴇᴍᴘᴇʀᴏʀ",
            0x1260F6, 0xEE1DD8, 0x5EA1FF, 0x45E6F6, 0xFF85EA),
    DEMON_KING("demon_king_flow", "ᴅᴇᴍᴏɴ ᴋɪɴɢ",
            0x1243DF, 0x32C9FF, 0x759AFF, 0x48CFFF, 0xA4F6FF),
    DRIBBLER("dribbler_flow", "ᴅʀɪʙʙʟᴇʀ",
            0xEE2409, 0xFFAB0B, 0xFFF04F, 0xFF871C, 0xFF4025),
    SNAKE("snake_flow", "sɴᴀᴋᴇ",
            0x7221EF, 0x63FF04, 0xAE74FF, 0xD7FFBF, 0x64FF16),
    CONTRARIAN("contrarian_flow", "ᴄᴏɴᴛʀᴀʀɪᴀɴ",
            0x00DDFB, 0xFFE711, 0x17DDFF, 0xB2FFFF, 0xFFF51B),
    DEMON_WINGS("demon_wings_flow", "ᴅᴇᴍᴏɴ ᴡɪɴɢs",
            0xFF008B, 0xF330FF, 0xFF298C, 0xFFD4FF, 0xFF38EF),
    WILD_CARD("wild_card_flow", "ᴡɪʟᴅ ᴄᴀʀᴅ",
            0xFF5100, 0xFFFF12, 0xFF630D, 0xFFAC09, 0xFFFF47),
    ACE_EATER("ace_eater_flow", "ᴀᴄᴇ ᴇᴀᴛᴇʀ",
            0x5000DA, 0xFA47FF, 0x9752FF, 0xEF3BFF, 0xFFCFFF),
    SINGULARITY("singularity_flow", "sɪɴɢᴜʟᴀʀɪᴛʏ",
            0x1039FB, 0x20FFFF, 0x4681FF, 0x16EBFF, 0xDDFFFF),
    PUZZLE("puzzle_flow", "ᴘᴜᴢᴢʟᴇ",
            0x1013B9, 0x04F8FF, 0x5555FF, 0x008CFF, 0x21FFFF),
    MONSTER("monster_flow", "ᴍᴏɴsᴛᴇʀ",
            0x201605, 0xFFF600, 0xFF9511, 0xFFF400, 0xFFFA86),
    STEALTH("stealth_flow", "sᴛᴇᴀʟᴛʜ",
            0x079325, 0x59FF08, 0x14C734, 0x43FF08, 0xC1FF94),
    ICE("ice_flow", "ɪᴄᴇ",
            0x238BFF, 0xB4FEFF, 0x4EAFFF, 0x70F5FF, 0xEEFDFE),
    GENIUS("genius_flow", "ɢᴇɴɪᴜs",
            0x960067, 0xFF22EB, 0xFF4AC4, 0xFF21EC, 0xFFD6FA),
    MAGICIAN("magician_flow", "ᴍᴀɢɪᴄɪᴀɴ ғʟᴏᴡ",
            0xC700FF, 0xFF87F4, 0xDD43FF, 0xFF73F4, 0xFFEDFC),
    TRAP("trap_flow", "ᴛʀᴀᴘ",
            0x0066B7, 0x00FFFB, 0x268FFF, 0x00E6FF, 0xA0FFFF),
    KINGS_AUTHORITY("kings_authority_flow", "ᴋɪɴɢ's ᴀᴜᴛʜᴏʀɪᴛʏ",
            0x69000D, 0xFF1426, 0xCE0721, 0xFF1724, 0xFFA6A2),
    BUTTERFLY_DANCER("butterfly_dancer_flow", "ʙᴜᴛᴛᴇʀғʟʏ ᴅᴀɴᴄᴇʀ",
            0x60F300, 0xFFFF53, 0x76FF04, 0xF6FF19, 0xFFFFCD),
    MASTER_OF_ALL_TRADES("master_of_all_trades_flow", "ᴍᴀsᴛᴇʀ ᴏғ ᴀʟʟ ᴛʀᴀᴅᴇs",
            0x6620E7, 0xEA90FF, 0x9551FF, 0xD771FF, 0xFFF0FF),
    GODSPEED("godspeed_flow", "ɢᴏᴅsᴘᴇᴇᴅ",
            0x00BDED, 0xFFAB26, 0x24DAFF, 0xF2FFFF, 0xFFAB26),
    CROWN_MESSENGER("crown_messenger_flow", "ᴄʀᴏᴡɴ ᴍᴇssᴇɴɢᴇʀ",
            0x00EE32, 0xFF520E, 0x27FF4B, 0xFFF790, 0xFF5122);

    private final String id;
    private final Component name;
    private final int iconTop;
    private final int iconBottom;

    FlowAppearance(String id, String label, int iconTop, int iconBottom, int first, int middle, int last) {
        this.id = id;
        this.iconTop = iconTop;
        this.iconBottom = iconBottom;
        this.name = makeName(label, first, middle, last);
    }

    public String id() {
        return id;
    }

    public Component displayName() {
        return name.copy();
    }

    /** A single high-contrast hue from each flow's VFX, independent of scene lighting. */
    public int outlineColor() {
        return switch (this) {
            case AWAKENED_GENIUS -> 0xFF3AC8;
            case DESTRUCTIVE_IMPULSES -> 0x22F7E1;
            case CROW -> 0xB05EFF;
            case BEE_FREESTYLE -> 0xFFBC1C;
            case LIGHTNING -> 0xFA36E6;
            case EMPEROR -> 0x348CFF;
            case DEMON_KING -> 0x26BFFF;
            case DRIBBLER -> 0xFF5520;
            case SNAKE -> 0x72FF29;
            case CONTRARIAN -> 0x12F7FF;
            case DEMON_WINGS -> 0xFF299D;
            case WILD_CARD -> 0xFF9313;
            case ACE_EATER -> 0xC354FF;
            case SINGULARITY -> 0x51EFFF;
            case PUZZLE -> 0x117DFF;
            case MONSTER -> 0xFFE510;
            case STEALTH -> 0x43FF0A;
            case ICE -> 0x9EF7FF;
            case GENIUS -> 0xFF30DE;
            case MAGICIAN -> 0xFF67FB;
            case TRAP -> 0x16F7FF;
            case KINGS_AUTHORITY -> 0xFF0A1B;
            case BUTTERFLY_DANCER -> 0xDFFF32;
            case CROWN_MESSENGER -> 0x39FF56;
            case GODSPEED -> 0x8CF6FF;
            case MASTER_OF_ALL_TRADES -> 0xCD76FF;
        };
    }

    public int iconColor(int layer) {
        return switch (layer) {
            case 0 -> iconTop;
            case 1 -> iconBottom;
            default -> -1;
        };
    }

    public static Component makeName(String label, int first, int middle, int last) {
        int length = label.replace(" ", "").length();
        MutableComponent text = Component.empty();
        int letter = 0;
        for (int i = 0; i < label.length(); i++) {
            char glyph = label.charAt(i);
            float progress = (float) letter / Math.max(1, length - 1);
            int color = progress <= 0.5f
                    ? FastColor.ARGB32.lerp(progress * 2, first, middle)
                    : FastColor.ARGB32.lerp(progress * 2 - 1, middle, last);
            text.append(Component.literal(String.valueOf(glyph)).withStyle(style -> style.withBold(true).withColor(color)));
            if (glyph != ' ') {
                letter++;
            }
        }
        return text;
    }
}

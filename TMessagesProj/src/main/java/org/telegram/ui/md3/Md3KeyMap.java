package org.telegram.ui.md3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Semantic bridge between Telegram theme color keys (addressed by the string names used in
 * {@code ThemeColors}, which resolve through {@code ThemeColors.stringKeyToInt}) and Material
 * Design 3 roles.
 *
 * <p>Keys registered with {@link #ALPHA} keep the alpha of the color they replace: those are
 * translucent state layers (ripples, selection overlays, dividers) where transparency itself
 * carries meaning.
 *
 * <p>Keys that are not listed keep their Telegram color, so the skin degrades gracefully: a
 * feature that is not mapped yet still looks native instead of receiving a meaningless tone.
 */
public final class Md3KeyMap {

    public static final boolean SOLID = false;
    public static final boolean ALPHA = true;

    public static final class Entry {
        public final String key;
        public final int role;
        public final boolean preserveAlpha;

        Entry(String key, int role, boolean preserveAlpha) {
            this.key = key;
            this.role = role;
            this.preserveAlpha = preserveAlpha;
        }
    }

    private static final List<Entry> ENTRIES;
    private static final Map<String, Entry> BY_NAME;

    static {
        List<Entry> entries = new ArrayList<>(300);

        // Surfaces: windows, app bars, sheets, panels.
        md3(entries, Md3ColorScheme.SURFACE,
            "windowBackgroundWhite", "dialogBackgroundGray");
        md3(entries, Md3ColorScheme.SURFACE_CONTAINER_LOW,
            "windowBackgroundGray");
        md3(entries, Md3ColorScheme.SURFACE_CONTAINER,
            "actionBarDefault", "actionBarDefaultArchived", "chats_menuBackground",
            "chats_menuTopBackground", "chats_menuTopBackgroundCats", "chat_messagePanelBackground",
            "chat_emojiPanelBackground");
        md3(entries, Md3ColorScheme.SURFACE_CONTAINER_HIGH,
            "chat_inBubble", "graySection", "actionBarDefaultSubmenuBackground", "dialogBackground",
            "dialogSearchBackground", "chats_archiveBackground",
            "chat_botKeyboardButtonBackground", "chat_goDownButton", "chat_topPanelBackground",
            "stickers_menu", "chat_emojiSearchBackground");
        md3(entries, Md3ColorScheme.SURFACE_CONTAINER_HIGHEST,
            "chat_inBubbleSelected", "chat_serviceBackground", "chat_serviceBackgroundSelected",
            "chat_botKeyboardButtonBackgroundPressed", "chat_unreadMessagesStartBackground");
        md3(entries, Md3ColorScheme.SURFACE_VARIANT,
            "windowBackgroundUnchecked", "switchTrack", "switch2Track", "switchTrackBlue",
            "chats_unreadCounterMuted", "chat_inFileBackground", "chat_inFileBackgroundSelected",
            "chat_inReactionButtonBackground", "chat_outReactionButtonBackground",
            "groupcreate_spanBackground", "dialogLineProgressBackground");

        // Primary text and icons.
        md3(entries, Md3ColorScheme.ON_SURFACE,
            "dialogTextBlack", "dialogSearchText", "windowBackgroundWhiteBlackText",
            "windowBackgroundCheckText", "actionBarDefaultIcon", "actionBarDefaultTitle",
            "actionBarDefaultArchivedIcon", "actionBarDefaultArchivedTitle", "actionBarDefaultSearch",
            "actionBarDefaultArchivedSearch", "chats_name", "chats_nameArchived", "chats_nameMessage",
            "chats_nameMessage_threeLines", "chats_nameMessageArchived",
            "chats_nameMessageArchived_threeLines", "chats_menuItemText", "chats_menuName",
            "chat_messagePanelText", "chat_messageTextIn", "chat_inContactNameText",
            "chat_inAudioTitleText", "chat_emojiPanelTrendingTitle", "profile_title",
            "profile_status");

        // Secondary text and icons.
        md3(entries, Md3ColorScheme.ON_SURFACE_VARIANT,
            "windowBackgroundWhiteGrayText", "windowBackgroundWhiteGrayText2",
            "windowBackgroundWhiteGrayText3", "windowBackgroundWhiteGrayText4",
            "windowBackgroundWhiteGrayText5", "windowBackgroundWhiteGrayText6",
            "windowBackgroundWhiteGrayText7", "windowBackgroundWhiteGrayText8",
            "windowBackgroundWhiteGrayIcon", "windowBackgroundWhiteHintText",
            "windowBackgroundWhiteValueText", "dialogTextGray", "dialogTextGray2", "dialogTextGray3",
            "dialogTextGray4", "dialogTextHint", "dialogIcon", "dialogSearchHint", "dialogSearchIcon",
            "actionBarDefaultSubtitle", "actionBarDefaultSearchPlaceholder",
            "actionBarDefaultSubmenuItemIcon",
            "chats_message", "chats_messageArchived", "chats_message_threeLines", "chats_date",
            "chats_date_bold", "chats_menuItemIcon", "chats_menuPhone", "chats_menuPhoneCats",
            "chats_pinnedIcon", "chats_muteIcon", "chats_sentClock", "chat_messagePanelHint",
            "chat_messagePanelIcons", "chat_messagePanelCancelInlineBot", "chat_inTimeText",
            "chat_inTimeSelectedText", "chat_inViews", "chat_inViewsSelected",
            "chat_inAudioDurationText", "chat_inAudioPerfomerText", "chat_inAudioDurationSelectedText",
            "chat_inAudioPerfomerSelectedText", "chat_inFileInfoText", "chat_inFileInfoSelectedText",
            "chat_inContactPhoneText", "chat_inContactPhoneSelectedText", "chat_inReplyMessageText",
            "chat_inReplyMediaMessageText", "chat_inReplyMediaMessageSelectedText", "chat_adminText",
            "chat_adminSelectedText", "chat_inMenu", "chat_inMenuSelected", "chat_inReactionButtonText",
            "chat_emojiPanelIcon", "chat_emojiPanelEmptyText", "chat_emojiPanelStickerSetName",
            "chat_emojiPanelStickerSetNameIcon", "chat_emojiPanelBackspace",
            "chat_emojiPanelTrendingDescription", "chat_emojiBottomPanelIcon", "chat_emojiSearchIcon",
            "chat_attachIcon", "chat_attachUnactiveTab", "chat_attachPermissionImage",
            "chat_attachPermissionText", "chat_attachEmptyImage", "chat_serviceIcon",
            "chat_topPanelMessage", "chat_topPanelClose", "chat_unreadMessagesStartText",
            "chat_unreadMessagesStartArrowIcon", "chat_lockIcon", "chat_inlineResultIcon",
            "emptyListPlaceholder", "profile_tabText", "chat_searchPanelIcons",
            "chat_inReactionButtonTextSelected");

        // Primary accent.
        md3(entries, Md3ColorScheme.PRIMARY,
            "windowBackgroundWhiteBlueText", "windowBackgroundWhiteBlueText2",
            "windowBackgroundWhiteBlueText3", "windowBackgroundWhiteBlueText4",
            "windowBackgroundWhiteBlueText5", "windowBackgroundWhiteBlueText6",
            "windowBackgroundWhiteBlueText7", "windowBackgroundWhiteBlueHeader",
            "windowBackgroundWhiteBlueButton", "windowBackgroundWhiteBlueIcon",
            "windowBackgroundWhiteLinkText", "dialogTextBlue", "dialogTextBlue2", "dialogTextBlue4",
            "dialogTextLink", "dialogButton", "dialogInputFieldActivated", "dialogLineProgress",
            "dialogCheckboxSquareBackground", "dialogRoundCheckBox", "dialogRadioBackgroundChecked",
            "progressCircle", "undo_cancelColor", "chats_unreadCounter", "chats_attachMessage",
            "chats_actionMessage", "chats_sentCheck", "chats_sentReadCheck", "chats_onlineCircle",
            "chats_menuItemCheck", "chats_verifiedBackground", "featuredStickers_addButton",
            "featuredStickers_addButton2", "featuredStickers_buttonProgress", "chat_messagePanelSend",
            "chat_messagePanelCursor", "chat_messagePanelVoiceBackground",
            "chat_messagePanelVoicePressed", "chat_fieldOverlayText", "chat_inReplyLine",
            "chat_inReplyNameText", "chat_inForwardedNameText", "chat_inViaBotNameText",
            "chat_inInstant", "chat_inInstantSelected", "chat_inPreviewInstantText",
            "chat_inPreviewLine", "chat_inFileNameText", "chat_inAudioSeekbarFill",
            "chat_inVoiceSeekbarFill", "chat_inContactBackground", "chat_inLoader",
            "chat_inLoaderSelected", "chat_inLoaderPhoto", "chat_inLocationBackground",
            "chat_messageLinkIn", "chat_serviceLink", "chat_TextSelectionCursor",
            "chat_topPanelLine", "chat_topPanelTitle", "chat_addContact",
            "chat_attachActiveTab", "chat_attachCheckBoxBackground", "chat_attachGalleryBackground",
            "chat_attachPhotoBackground", "chat_emojiPanelIconSelected", "chat_emojiPanelNewTrending",
            "chat_emojiPanelStickerPackSelectorLine", "chat_emojiPanelStickerSetNameHighlight",
            "chat_botKeyboardButtonText", "chat_botButtonText", "chat_botSwitchToInlineText",
            "chat_textSelectBackground", "chat_goDownButtonCounterBackground", "profile_verifiedBackground",
            "profile_actionBackground", "profile_creatorIcon", "profile_tabSelectedLine",
            "profile_tabSelectedText", "botKeyboard_button_primary", "chats_archivePinBackground",
            "chat_inPollCorrectAnswer");

        md3(entries, Md3ColorScheme.ON_PRIMARY,
            "dialogCheckboxSquareCheck", "dialogRoundCheckBoxCheck", "switchTrackBlueThumbChecked",
            "chats_unreadCounterText", "chats_verifiedCheck", "chat_inContactIcon",
            "chat_inLocationIcon", "chat_messagePanelVoiceDuration", "featuredStickers_addedIcon",
            "profile_verifiedCheck", "profile_actionIcon", "chat_attachCheckBoxCheck",
            "featuredStickers_buttonText", "chat_goDownButtonCounter");

        // Outgoing message: MD3 primary container with high-contrast content.
        md3(entries, Md3ColorScheme.PRIMARY_CONTAINER,
            "chats_actionBackground", "chat_outBubble", "chat_outBubbleSelected", "chat_outBubbleGradient", "chat_outBubbleGradient2",
            "chat_outBubbleGradient3", "chat_outBubbleGradientAnimated", "chat_outCodeBackground",
            "chat_outTableBackground");
        md3(entries, Md3ColorScheme.ON_PRIMARY_CONTAINER,
            "chats_actionIcon", "chat_messageTextOut", "chat_outTimeText", "chat_outTimeSelectedText", "chat_outReplyLine",
            "chat_outReplyLine2", "chat_outReplyNameText", "chat_outReplyMessageText",
            "chat_outReplyMediaMessageText", "chat_outReplyMediaMessageSelectedText",
            "chat_outForwardedNameText", "chat_outViaBotNameText", "chat_outAdminText",
            "chat_outAdminSelectedText", "chat_outInstant", "chat_outInstantSelected",
            "chat_outPreviewInstantText", "chat_outPreviewLine", "chat_outFileNameText",
            "chat_outFileInfoText", "chat_outFileInfoSelectedText", "chat_outAudioTitleText",
            "chat_outAudioDurationText", "chat_outAudioPerfomerText", "chat_outAudioDurationSelectedText",
            "chat_outAudioPerfomerSelectedText", "chat_outContactNameText", "chat_outContactPhoneText",
            "chat_outViews", "chat_outSentClock", "chat_outMenu", "chat_messageLinkOut",
            "chat_outReactionButtonText", "chat_outContactIcon", "chat_outLocationIcon",
            "chat_outLoader", "chat_outLoaderSelected", "chat_outVoiceSeekbarFill",
            "chat_outAudioSeekbarFill");

        // Tertiary / secondary accents keep Telegram's semantic colors.
        md3(entries, Md3ColorScheme.TERTIARY,
            "windowBackgroundWhiteGreenText", "windowBackgroundWhiteGreenText2", "chats_secretIcon",
            "chats_secretName", "botKeyboard_button_success");
        md3(entries, Md3ColorScheme.SECONDARY,
            "chat_attachContactBackground", "chat_attachLocationBackground", "chat_attachPollBackground",
            "chat_attachAudioBackground", "botKeyboard_button_danger");
        md3(entries, Md3ColorScheme.ON_SECONDARY,
            "chats_archiveIcon", "chats_archiveText");

        // Errors.
        md3(entries, Md3ColorScheme.ERROR,
            "text_RedBold", "text_RedRegular", "chats_draft", "chats_sentError",
            "chat_messagePanelVoiceDelete", "chat_inPollWrongAnswer");
        md3(entries, Md3ColorScheme.ON_ERROR,
            "chats_sentErrorIcon", "featuredStickers_unread");

        // Outlines and dividers.
        md3(entries, Md3ColorScheme.OUTLINE,
            "dialogInputField", "windowBackgroundWhiteInputField", "switchTrackBlueThumb",
            "chat_inTableBorder", "chat_outTableBorder", "chats_archivePullDownBackgroundActive",
            "chat_attachPermissionMark", "voipgroup_searchBackground", "groupcreate_cursor");
        md3(entries, Md3ColorScheme.OUTLINE_VARIANT,
            "divider", "dialogGrayLine", "dialogShadowLine", "actionBarDefaultSubmenuSeparator",
            "windowBackgroundGrayShadow", "chats_menuTopShadow", "chats_menuTopShadowCats",
            "chat_messagePanelShadow", "chat_emojiPanelShadowLine", "chat_inBubbleShadow",
            "chats_archivePullDownBackground", "groupcreate_sectionShadow");

        // Inverse surfaces: hints, undo bars.
        md3(entries, Md3ColorScheme.INVERSE_SURFACE,
            "chat_gifSaveHintBackground", "undo_background");
        md3(entries, Md3ColorScheme.INVERSE_ON_SURFACE,
            "chat_gifSaveHintText", "undo_infoColor");

        // Tonal containers for chips and controls.
        md3(entries, Md3ColorScheme.SECONDARY_CONTAINER);
        md3(entries, Md3ColorScheme.PRIMARY_CONTAINER,
            "chat_inCodeBackground", "chat_inTableBackground");

        // State layers: colour from the role, transparency from the original theme.
        alpha(entries, Md3ColorScheme.PRIMARY,
            "listSelectorSDK21", "windowBackgroundWhiteLinkSelection", "dialogButtonSelector",
            "dialogLinkSelection", "chats_actionPressedBackground", "chat_selectedBackground",
            "chat_linkSelectBackground", "chat_inTextSelectionHighlight", "chats_tabletSelectedOverlay", "chats_pinnedOverlay", "chats_tabUnreadActiveBackground",
            "featuredStickers_addButtonPressed", "profile_actionPressedBackground", "stickers_menuSelector",
            "switchTrackBlueSelector", "switchTrackBlueSelectorChecked", "switchTrackChecked",
            "switch2TrackChecked", "profile_tabSelector", "statisticChartRipple");
        alpha(entries, Md3ColorScheme.INVERSE_SURFACE,
            "chat_mediaTimeBackground");
        alpha(entries, Md3ColorScheme.INVERSE_ON_SURFACE,
            "chat_mediaTimeText");
        alpha(entries, Md3ColorScheme.ON_SURFACE,
            "chat_inBubbleSelectedOverlay", "actionBarDefaultSelector", "actionBarDefaultArchivedSelector", "chat_serviceText");
        alpha(entries, Md3ColorScheme.ON_PRIMARY_CONTAINER,
            "chat_outBubbleGradientSelectedOverlay", "chat_outMenuSelected", "chat_outViewsSelected", "chat_outSentClockSelected",
            "chat_outReactionButtonTextSelected", "chat_outAudioSeekbar",
            "chat_outAudioSeekbarSelected", "chat_outAudioCacheSeekbar", "chat_outVoiceSeekbar",
            "chat_outVoiceSeekbarSelected", "chat_outFileProgress", "chat_outFileProgressSelected",
            "chat_outAudioProgress", "chat_outAudioSelectedProgress");
        alpha(entries, Md3ColorScheme.ON_SURFACE_VARIANT,
            "chat_inAudioSeekbar", "chat_inAudioSeekbarSelected", "chat_inAudioCacheSeekbar",
            "chat_inVoiceSeekbar", "chat_inVoiceSeekbarSelected", "chat_inFileProgress",
            "chat_inFileProgressSelected", "chat_inAudioProgress", "chat_inAudioSelectedProgress",
            "chat_inSentClockSelected");

        ENTRIES = Collections.unmodifiableList(entries);
        Map<String, Entry> byName = new HashMap<>(entries.size() * 2);
        for (Entry entry : entries) {
            byName.put(entry.key, entry);
        }
        BY_NAME = Collections.unmodifiableMap(byName);
    }

    private Md3KeyMap() {
    }

    private static void md3(List<Entry> out, int role, String... keys) {
        for (String key : keys) {
            out.add(new Entry(key, role, SOLID));
        }
    }

    private static void alpha(List<Entry> out, int role, String... keys) {
        for (String key : keys) {
            out.add(new Entry(key, role, ALPHA));
        }
    }

    public static List<Entry> entries() {
        return ENTRIES;
    }

    public static Entry get(String telegramKeyName) {
        return BY_NAME.get(telegramKeyName);
    }

    public static int roleOf(String telegramKeyName) {
        Entry entry = BY_NAME.get(telegramKeyName);
        return entry == null ? -1 : entry.role;
    }
}

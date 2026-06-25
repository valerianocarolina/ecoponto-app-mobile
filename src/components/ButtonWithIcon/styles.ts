import { StyleSheet } from "react-native";
import { colors } from "../../styles/colors";

export const styles = StyleSheet.create({
    button: {
        display: "flex",
        alignItems: "center",
        gap: 16,
        padding: 16,
        borderRadius: 12,
        borderColor: colors.border,
        borderStyle: "solid",
        borderWidth: 1,
        backgroundColor: colors.card,
        textAlign: "left",
        cursor: "pointer",
        width: "100%",
        height: "auto",
        fontFamily: "inherit",
        justifyContent: "flex-start"
    },
    icon: {
        width: 48,
        height: 48,
        minWidth: 48,
        borderRadius: 12,
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        backgroundColor: colors.secondary,
        color: colors.primary
    },
    text: {
        display: "flex",
        flexDirection: "column",
        gap: 1,
        color: colors.mutedForeground,
    },
    textTitle: {
        fontWeight: 600,
        fontSize: 16,
        fontFamily: "sans-serif",
        color: colors.foreground
    },
    secondaryButton: {
        display: "flex",
        flexDirection: "row",
        alignItems: "center",
        justifyContent: "center",
        paddingVertical: 12,
        paddingHorizontal: 0,
        gap: 8,
        borderRadius: 12,
        borderColor: colors.border,
        borderStyle: "solid",
        borderWidth: 1,
        backgroundColor: colors.background,
        cursor: "pointer",
        width: "100%",
        height: "auto",
    },
    secondaryTextTitle: {
        fontWeight: 500,
        fontSize: 14,
        fontFamily: "sans-serif",
        color: colors.foreground
    }
});
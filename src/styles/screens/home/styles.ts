import { StyleSheet } from "react-native";

export const styles = StyleSheet.create({
    screen: {
        minHeight: "100%",
        display: "flex",
        flexDirection: "column",
        justifyContent: "center",
        alignItems: "center",
        padding: 24,
    },
    container: {
        width: "100%",
        maxWidth: 420,
        display: "flex",
        flexDirection: "column",
        gap: 16,
        alignItems: "center",
    },
});
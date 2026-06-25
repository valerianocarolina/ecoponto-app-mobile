import { View, Text, Pressable } from "react-native";
import { styles } from "./styles";

type Props = {
  type?: "primary" | "secondary";
  title: string;
  description?: string;
  icon: React.ReactNode;
  onPress: () => void;
};

export function Button({
  type = "primary",
  title,
  description,
  icon,
  onPress,
}: Props) {
  return type === "primary" ? (
    <Pressable style={styles.button} onPress={onPress}>
      <View style={styles.icon}>{icon}</View>

      <View style={styles.text}>
        <Text style={styles.textTitle}>{title}</Text>

        {description && <Text>{description}</Text>}
      </View>
    </Pressable>
  ) : (
    <Pressable style={styles.secondaryButton} onPress={onPress}>
      {icon}

      <Text style={styles.secondaryTextTitle}>{title}</Text>
    </Pressable>
  );
}
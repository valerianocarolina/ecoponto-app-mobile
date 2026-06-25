import { styles } from "./styles";
import { View } from "react-native";
import { Recycle } from "lucide-react-native/icons";

export function AppIcon({ size = 56 }: { size?: number }) {
  return (
    <View style={[{ width: size, height: size }, styles.appIcon]}>
      <Recycle
        size={size * 0.5}
        color="white"
      />
    </View>
  );
}
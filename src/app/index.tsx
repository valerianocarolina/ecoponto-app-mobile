import { View, Text } from "react-native";
import { User, Building2 } from "lucide-react-native";

import { styles } from "../styles/screens/home/styles";
import { Button } from "../components/ButtonWithIcon/ButtonWithIcon";
import { AppIcon } from "../components/AppIcon/AppIcon";

export default function Home() {
  return (
    <View style={styles.screen}>
      <View style={styles.container}>
        <AppIcon />

        <Text>EcoPonto</Text>

        <Text>
          Encontre pontos de coleta ou gerencie seus pontos
        </Text>

        <Button
          title="Sou cliente"
          description="Encontre pontos de coleta próximos a você"
          icon={<User size={24} />}
          onPress={() => {}}
        />

        <Button
          title="Sou empresa"
          description="Gerencie seus pontos de reciclagem"
          icon={<Building2 size={24} />}
          onPress={() => {}}
        />
      </View>
    </View>
  );
}
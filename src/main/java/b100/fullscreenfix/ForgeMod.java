package b100.fullscreenfix;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Global.MODID)
public class ForgeMod {

	public ForgeMod() {
		if(FMLEnvironment.dist == Dist.CLIENT) {
			ClientSetup.init();
		}
	}

}

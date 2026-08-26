package com.kintux.alphasticskies.client;



import net.fabricmc.api.ClientModInitializer;

public class AlphasticSkiesClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		AlphasticSkiesCommands.register();
		
	}
}
package com.permafrost.item;

import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

/** Нож для разделки туш (и слабое оружие). */
public class KnifeItem extends SwordItem {
    public KnifeItem(Tier tier, Properties properties) {
        super(tier, 1, -1.8F, properties);
    }
}

package com.wintercogs.beyonddimensions.fabric;

import com.wintercogs.beyonddimensions.api.menu.workbench.PlayerWorkbenches;

/** 挂接在 Player 上的持久化工作台数据持有接口（替代 1.20.1 Forge Player Capability）。 */
public interface PlayerWorkbenchesHolder
{
    PlayerWorkbenches beyonddimensions$getWorkbenches();

    void beyonddimensions$setWorkbenches(PlayerWorkbenches workbenches);
}

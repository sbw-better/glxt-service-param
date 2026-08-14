package com.citics.glxt.taExport.mapper;

import com.citics.glxt.taExport.domain.TaSellerSendConf;
import com.citics.glxt.taExport.entity.TradeCalendarProdStatus;
import com.citics.glxt.taExport.model.dto.TaSellerSendConfDto;
import com.citics.glxt.taExport.model.dto.TradeCalendarProdStatusDto;

import java.util.List;

public interface TaExportEntryMapper {

    List<TradeCalendarProdStatus> tradeCalendarProdStatus(TradeCalendarProdStatusDto dto);

    List<TaSellerSendConf> selectTaSellerSendConf(TaSellerSendConfDto dto);

    List<TradeCalendarProdStatus> selectTradeCalendarProdStatus(Long configId);
}


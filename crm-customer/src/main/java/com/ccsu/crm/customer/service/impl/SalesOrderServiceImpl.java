/**
 * @author hellowolrd  2026-06-22 15:30:00
 * @description: 销售订单服务实现类
 */
package com.ccsu.crm.customer.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.customer.entity.SalesOrder;
import com.ccsu.crm.customer.mapper.SalesOrderMapper;
import com.ccsu.crm.customer.service.SalesOrderService;
import com.ccsu.crm.customer.vo.MonthlySalesVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalesOrderServiceImpl extends ServiceImpl<SalesOrderMapper, SalesOrder> implements SalesOrderService {

    @Override
    public List<MonthlySalesVO> getMonthlySales(String startDate, String endDate) {
        // 查询原始月度数据
        List<MonthlySalesVO> monthlySales = baseMapper.selectMonthlySales(startDate, endDate);

        // 计算环比增长率
        BigDecimal prevAmount = null;
        for (MonthlySalesVO vo : monthlySales) {
            if (prevAmount != null && prevAmount.compareTo(BigDecimal.ZERO) != 0) {
                // 环比增长率 = (当前月 - 上月) / 上月 * 100
                BigDecimal growthRate = vo.getTotalAmount()
                        .subtract(prevAmount)
                        .divide(prevAmount, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"))
                        .setScale(2, RoundingMode.HALF_UP);
                vo.setGrowthRate(growthRate);
            } else {
                // 首月或上月为0，增长率为null
                vo.setGrowthRate(null);
            }
            prevAmount = vo.getTotalAmount();
        }

        return monthlySales;
    }
}

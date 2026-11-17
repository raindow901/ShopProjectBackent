package com.test.mapper;

import com.test.dto.BarDto;
import com.test.dto.LineDto;
import com.test.dto.StackedDto;
import com.test.entity.OrderDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.test.vo.ResultVO;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 订单详情表 Mapper 接口
 * </p>
 *
 * @author test
 * @since 2026-09-06
 */
public interface OrderDetailMapper extends BaseMapper<OrderDetail> {
    @Select({"select product_name name,sum(product_quantity) value from order_detail group by product_name"})
    public List<BarDto> barList();
    @Select({"select date_format(create_time,'%Y-%m-%d') date,sum(product_quantity) value from order_detail group by date_format(create_time,'%Y-%m-%d')"})
    public List<LineDto> LineList();
    @Select({"select product_name name from product_info"})
    public List<String> getProductNames();
    @Select({"select date_format(create_time,'%Y-%m-%d') dates from order_detail group by date_format(create_time,'%Y-%m-%d')"})
    public List<String> getStackDates();
    @Select({"select product_name name,\n" +
            "       dates.date ,\n" +
            "       (select coalesce(sum(product_quantity),0) count from order_detail\n" +
            "       where product_info.product_id = order_detail.product_id\n" +
            "       and date_format(order_detail.create_time,'%Y-%m-%d') = dates.date) count\n" +
            "       from product_info ,\n" +
            "       (select distinct date_format(create_time,'%Y-%m-%d') date from order_detail) dates\n" +
            "       where product_name = #{productName} order by dates.date"})
    public List<StackedDto> getData(String productName);

}

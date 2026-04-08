//package com.jyx.healthsys.task;
//
//import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
//import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//@Component
//public class mytask {
//@Autowired
//    private RehabilitationPlanMapper rehabilitationPlanMapper;
//   //每天0点清楚今日计划 删除表中is_daily_plan=1的数据
////    @Scheduled(cron = "0 0 0 * * ?")
////    public void clearDailyPlan(){
////        QueryWrapper<RehabilitationPlan> queryWrapper = new QueryWrapper<>();
////        queryWrapper.eq("is_daily_plan",1);
////        rehabilitationPlanMapper.delete(queryWrapper);
////    }
//   @Scheduled(cron = "0 0 0 * * ?")
//   public void clearDailyPlan() {
//       // 检查是否有 is_daily_plan 为 1 的记录
//       QueryWrapper<RehabilitationPlan> queryWrapper = new QueryWrapper<>();
//       queryWrapper.eq("is_daily_plan", 1);
//
//       int count = Math.toIntExact(rehabilitationPlanMapper.selectCount(queryWrapper)); // 查询符合条件的记录数
//
//       if (count > 0) {
//           // 构造更新条件
//           UpdateWrapper<RehabilitationPlan> updateWrapper = new UpdateWrapper<>();
//           updateWrapper.eq("is_daily_plan", 1); // 条件：is_daily_plan 为 1
//
//           // 设置更新的字段和值
//           RehabilitationPlan rehabilitationPlan = new RehabilitationPlan();
//           rehabilitationPlan.setIsDailyPlan(false); // 将 is_daily_plan 更新为 0
//
//           // 执行更新操作
//           rehabilitationPlanMapper.update(rehabilitationPlan, updateWrapper);
//
//           System.out.println("将 is_daily_plan 为 1 的记录更新为 0");
//       } else {
//           System.out.println("没有 is_daily_plan 为 1 的记录，任务不执行");
//       }
//   }
//
//}

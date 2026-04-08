package com.jyx.healthsys.mapper;

import com.jyx.healthsys.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 金义雄
 * @since 2023-02-23
 */
public interface UserMapper extends BaseMapper<User> {
    //这个方法是用来根据用户ID查询其拥有的角色名称列表的
    public List<String> getRoleNameByUserId(Integer userId);
    /**
     * 获取用户年龄区间统计数据
     */
    @Select("SELECT " +
            "CASE " +
            "  WHEN age BETWEEN 0 AND 18 THEN '0-18岁' " +
            "  WHEN age BETWEEN 19 AND 30 THEN '19-30岁' " +
            "  WHEN age BETWEEN 31 AND 50 THEN '31-50岁' " +
            "  ELSE '50岁以上' " +
            "END AS age_range, " +
            "COUNT(*) AS count " +
            "FROM j_body " +
            "GROUP BY age_range")
    List<Map<String, Object>> getUserAgeStatistics();

    @Select("SELECT " +
            "CASE " +
            "  WHEN exercise = 1 THEN '已康复' " +
            "  ELSE '未康复' " +
            "END AS recovery_status, " +
            "COUNT(*) AS count " +
            "FROM j_body " +
            "GROUP BY exercise")
    List<Map<String, Object>> getRecoveryStatistics();

    @Select("SELECT " +
            "CASE " +
            "  WHEN weight BETWEEN 0 AND 50 THEN '0-50kg' " +
            "  WHEN weight BETWEEN 51 AND 70 THEN '51-70kg' " +
            "  WHEN weight BETWEEN 71 AND 90 THEN '71-90kg' " +
            "  ELSE '90kg以上' " +
            "END AS weight_range, " +
            "COUNT(*) AS count " +
            "FROM j_body " +
            "GROUP BY weight_range")
    List<Map<String, Object>> getWeightStatistics();

    @Select("SELECT u.*, d.name AS diseaseName " +
            "FROM j_user u " +
            "LEFT JOIN disease d ON u.disease_id = d.id " +
            "WHERE u.id = #{id}")
    User getUserWithDiseaseById(@Param("id") Integer id);
    @Select("SELECT u.*, d.name AS diseaseName " +
            "FROM j_user u " +
            "LEFT JOIN disease d ON u.disease_id = d.id " +
            "WHERE u.doctor_id = #{doctorId}")
    List<User> getUserByDoctorId(Integer doctorId);
}

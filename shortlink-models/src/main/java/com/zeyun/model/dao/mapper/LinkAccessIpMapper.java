package com.zeyun.model.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeyun.model.dao.entity.LinkAccessDO;
import com.zeyun.model.dto.resp.StatsDayTrendRespDTO;
import com.zeyun.model.dto.resp.StatsHourCountRespDTO;
import com.zeyun.model.dto.resp.StatsNameValueRespDTO;
import com.zeyun.model.dto.resp.StatsTopLinkRespDTO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

public interface LinkAccessIpMapper extends BaseMapper<LinkAccessDO> {

	@Select("""
			SELECT COUNT(1)
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			  AND a.create_time >= #{start}
			  AND a.create_time < #{end}
			""")
	Long countPvBetween(@Param("userId") Long userId, @Param("start") Date start, @Param("end") Date end);

	@Select("""
			SELECT COUNT(DISTINCT ip)
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			  AND a.create_time >= #{start}
			  AND a.create_time < #{end}
			""")
	Long countUvBetween(@Param("userId") Long userId, @Param("start") Date start, @Param("end") Date end);

	@Select("""
			SELECT COUNT(1)
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			""")
	Long countTotalPv(@Param("userId") Long userId);

	@Select("""
			SELECT COUNT(DISTINCT ip)
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			""")
	Long countTotalUv(@Param("userId") Long userId);

	@Select("""
			SELECT HOUR(a.create_time) AS hour,
			       COUNT(1) AS pv
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			GROUP BY hour
			ORDER BY hour
			""")
	List<StatsHourCountRespDTO> selectHourPvTotal(@Param("userId") Long userId);

	@Select("""
			SELECT IFNULL(device, 'Unknown') AS name,
			       COUNT(1) AS value
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			GROUP BY name
			ORDER BY value DESC
			""")
	List<StatsNameValueRespDTO> selectDeviceDistributionTotal(@Param("userId") Long userId);

	@Select("""
			SELECT ip AS name,
			       COUNT(1) AS value
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			GROUP BY ip
			ORDER BY value DESC
			LIMIT #{limit}
			""")
	List<StatsNameValueRespDTO> selectTopIpsTotal(@Param("userId") Long userId, @Param("limit") Integer limit);

	@Select("""
			SELECT a.full_short_url AS fullShortUrl,
			       MAX(l.favicon) AS favicon,
			       MAX(l.description) AS description,
			       COUNT(1) AS pv,
			       COUNT(DISTINCT ip) AS uv
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			GROUP BY a.full_short_url
			ORDER BY pv DESC
			LIMIT #{limit}
			""")
	List<StatsTopLinkRespDTO> selectTopLinksTotal(@Param("userId") Long userId, @Param("limit") int limit);

	@Select("""
			SELECT DATE_FORMAT(a.create_time, '%Y-%m-%d') AS day,
			       COUNT(1) AS pv,
			       COUNT(DISTINCT ip) AS uv
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			  AND a.create_time >= #{start}
			  AND a.create_time < #{end}
			GROUP BY day
			ORDER BY day
			""")
	List<StatsDayTrendRespDTO> selectDayTrend(@Param("userId") Long userId, @Param("start") Date start, @Param("end") Date end);

	@Select("""
			SELECT HOUR(a.create_time) AS hour,
			       COUNT(1) AS pv
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			  AND a.create_time >= #{start}
			  AND a.create_time < #{end}
			GROUP BY hour
			ORDER BY hour
			""")
	List<StatsHourCountRespDTO> selectHourPv(@Param("userId") Long userId, @Param("start") Date start, @Param("end") Date end);

	@Select("""
			SELECT IFNULL(device, 'Unknown') AS name,
			       COUNT(1) AS value
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			  AND a.create_time >= #{start}
			  AND a.create_time < #{end}
			GROUP BY name
			ORDER BY value DESC
			""")
	List<StatsNameValueRespDTO> selectDeviceDistribution(@Param("userId") Long userId, @Param("start") Date start, @Param("end") Date end);

	@Select("""
			SELECT ip AS name,
			       COUNT(1) AS value
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			  AND a.create_time >= #{start}
			  AND a.create_time < #{end}
			GROUP BY ip
			ORDER BY value DESC
			LIMIT #{limit}
			""")
	List<StatsNameValueRespDTO> selectTopIps(@Param("userId") Long userId, @Param("start") Date start, @Param("end") Date end, @Param("limit") Integer limit);

	@Select("""
			SELECT a.full_short_url AS fullShortUrl,
			       MAX(l.favicon) AS favicon,
			       MAX(l.description) AS description,
			       COUNT(1) AS pv,
			       COUNT(DISTINCT ip) AS uv
			FROM t_link_access a
			JOIN t_link l ON a.full_short_url = l.full_short_url
			WHERE a.del_flag = 0
			  AND l.del_flag = 0
			  AND l.user_id = #{userId}
			  AND a.create_time >= #{start}
			  AND a.create_time < #{end}
			GROUP BY a.full_short_url
			ORDER BY pv DESC
			LIMIT #{limit}
			""")
	List<StatsTopLinkRespDTO> selectTopLinks(@Param("userId") Long userId, @Param("start") Date start, @Param("end") Date end, @Param("limit") int limit);
}

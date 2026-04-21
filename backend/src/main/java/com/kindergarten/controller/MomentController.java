package com.kindergarten.controller;

import com.kindergarten.common.core.domain.AjaxResult;
import com.kindergarten.entity.Moment;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/moments")
public class MomentController {

    private List<Moment> getDemoMoments() {
        List<Moment> moments = new ArrayList<>();

        Moment m1 = new Moment();
        m1.setId(1L); m1.setAuthorId(101L); m1.setAuthorName("王老师");
        m1.setAuthorAvatar("/static/images/avatar-teacher-wang.png");
        m1.setClassName("向阳班");
        m1.setContent("今天的小厨师体验活动非常成功！孩子们亲手制作了水果沙拉，不仅锻炼了动手能力，还认识了各种丰富的水果，大家都吃得很开心～🍓🍍🥝");
        m1.setImages("[\"/static/images/moment-food1.jpg\",\"/static/images/moment-food2.jpg\",\"/static/images/moment-food3.jpg\"]");
        m1.setLikeCount(24); m1.setCommentCount(8);
        m1.setCreateTime(LocalDateTime.now().minusHours(2));
        moments.add(m1);

        Moment m2 = new Moment();
        m2.setId(2L); m2.setAuthorId(102L); m2.setAuthorName("李老师");
        m2.setAuthorAvatar("/static/images/avatar-teacher-li.png");
        m2.setClassName("彩虹班");
        m2.setContent("科学小实验：会跳舞的葡萄。通过简单的实验，让孩子们感受到科学的魅力。观察葡萄在苏打水里的起伏，每一个孩子的眼神里都充满了好奇✨🔬");
        m2.setImages("[\"/static/images/moment-science1.jpg\"]");
        m2.setLikeCount(18); m2.setCommentCount(3);
        m2.setCreateTime(LocalDateTime.now().minusHours(5));
        moments.add(m2);

        Moment m3 = new Moment();
        m3.setId(3L); m3.setAuthorId(103L); m3.setAuthorName("陈老师");
        m3.setAuthorAvatar("/static/images/avatar-teacher-chen.png");
        m3.setClassName("阳光班");
        m3.setContent("户外活动时间，小朋友们在操场上快乐奔跑，享受阳光和运动的乐趣☀️⚽");
        m3.setImages("[\"/static/images/moment-outdoor1.jpg\",\"/static/images/moment-outdoor2.jpg\",\"/static/images/moment-outdoor3.jpg\",\"/static/images/moment-outdoor4.jpg\"]");
        m3.setLikeCount(32); m3.setCommentCount(12);
        m3.setCreateTime(LocalDateTime.now().minusDays(1));
        moments.add(m3);

        return moments;
    }

    @GetMapping("/list")
    public AjaxResult list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        try {
            List<Moment> allMoments = getDemoMoments();
            allMoments.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));

            int total = allMoments.size();
            int fromIndex = (page - 1) * pageSize;
            int toIndex = Math.min(fromIndex + pageSize, total);
            List<Moment> pageList = fromIndex < total ? allMoments.subList(fromIndex, toIndex) : new ArrayList<>();

            Map<String, Object> data = new HashMap<>();
            data.put("list", pageList);
            data.put("total", total);

            return AjaxResult.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> data = new HashMap<>();
            data.put("list", getDemoMoments());
            data.put("total", 3);
            return AjaxResult.success(data);
        }
    }

    @PostMapping("/{momentId}/like")
    public AjaxResult like(@PathVariable Long momentId, @RequestBody Map<String, Boolean> params) {
        Boolean isLiked = params.get("isLiked");
        return AjaxResult.success(isLiked ? "点赞成功" : "取消点赞");
    }

    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        return AjaxResult.success("删除成功");
    }
}

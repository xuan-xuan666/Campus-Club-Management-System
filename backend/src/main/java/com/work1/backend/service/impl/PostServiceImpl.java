package com.work1.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.work1.backend.common.BizException;
import com.work1.backend.common.PageParams;
import com.work1.backend.common.PageResult;
import com.work1.backend.common.ResultCode;
import com.work1.backend.dto.PostCreateDTO;
import com.work1.backend.entity.Club;
import com.work1.backend.entity.ClubPost;
import com.work1.backend.mapper.ClubMapper;
import com.work1.backend.mapper.ClubPostMapper;
import com.work1.backend.service.PostService;
import com.work1.backend.service.NotificationService;
import com.work1.backend.util.UserContext;
import com.work1.backend.vo.PostVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final ClubMapper clubMapper;
    private final ClubPostMapper postMapper;
    private final NotificationService notificationService;

    @Override
    public PageResult<PostVO> listByClub(Long clubId, Integer page, Integer size) {
        if (clubMapper.selectById(clubId) == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "社团不存在");
        }
        int pageNum = PageParams.page(page);
        int pageSize = PageParams.size(size);

        PageHelper.startPage(pageNum, pageSize);
        List<PostVO> list = postMapper.selectByClubId(clubId);
        PageInfo<PostVO> info = new PageInfo<>(list);
        return PageResult.of(info.getList(), info.getTotal(), pageNum, pageSize);
    }

    @Override
    public PageResult<PostVO> listMyClubPosts(Integer page, Integer size) {
        Club club = requireMyClub();
        return listByClub(club.getId(), page, size);
    }

    @Override
    public Long create(PostCreateDTO dto) {
        Club club = requireMyClub();

        ClubPost post = new ClubPost();
        post.setClubId(club.getId());
        post.setAuthorId(UserContext.getUserId());
        post.setTitle(dto.getTitle().trim());
        post.setContent(dto.getContent().trim());
        postMapper.insert(post);

        log.info("发布公告: postId={}, clubId={}, authorId={}", post.getId(), club.getId(), post.getAuthorId());

        // 通知社团全体成员（一次性批量写，人数变多也只是一条 SQL）
        notificationService.notifyClubMembers(club.getId(), club.getName(), post.getTitle(), post.getId());
        return post.getId();
    }

    @Override
    public void delete(Long postId) {
        Club club = requireMyClub();

        PostVO post = postMapper.selectById(postId);
        if (post == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "公告不存在");
        }
        // 只能删自己社团的公告，防止 A 社团管理员删 B 社团的
        if (!post.getClubId().equals(club.getId())) {
            throw new BizException(ResultCode.FORBIDDEN.getCode(), "无权删除其他社团的公告");
        }

        postMapper.deleteById(postId);
        log.info("删除公告: postId={}, clubId={}", postId, club.getId());
    }

    private Club requireMyClub() {
        Club club = clubMapper.selectByAdminId(UserContext.getUserId());
        if (club == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "你还没有管理任何社团");
        }
        return club;
    }
}

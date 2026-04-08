package com.jyx.healthsys.controller;

import com.jyx.Data_unification.Unification;
import com.jyx.healthsys.entity.LearningNotes;
import com.jyx.healthsys.service.LearningNotesService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("notes")
@RequiredArgsConstructor
public class LearningNoteController {
    private  final LearningNotesService learningNotesService;
    //新增
    @PostMapping("save")
    public Unification<Object> save(@RequestBody LearningNotes learningNotes){
        learningNotes.setCreateTime(LocalDate.now());
        boolean save = learningNotesService.save(learningNotes);
        if(save){
            return Unification.success("保存成功");
        }
        return Unification.fail();
    }
    //查询列表
    @GetMapping ("list")
    public Unification<List<LearningNotes>> list(){
        List<LearningNotes> list = learningNotesService.list();
        return Unification.success(list);

    }
    //删除
    @DeleteMapping("delete/{id}")
    public Unification<?> delete(@PathVariable Integer id){
        boolean b = learningNotesService.removeById(id);
        if(b){
            return Unification.success("删除成功");
        }
        else {
            return Unification.fail();
        }
    }
    //编辑
    @PutMapping("update")
    public Unification<?> update(@RequestBody LearningNotes learningNotes){
        if(learningNotes.getId()==null){
            return  Unification.fail("更新失败，记录id不能为空");
        }
        boolean b = learningNotesService.updateById(learningNotes);
        if(b){
            return Unification.success();
        }
        else {
            return Unification.fail();
        }

    }
}

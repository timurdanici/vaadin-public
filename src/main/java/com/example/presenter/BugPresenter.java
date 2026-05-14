package com.example.presenter;


import com.example.model.Bug;
import com.example.service.BugService;
import com.example.ui.view.BugListView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BugPresenter {

    private final BugService bugService;

    private BugListView view;

    public void setView(BugListView view) {
        this.view = view;
    }

    public void loadBugs(){
        view.showBugs(bugService.findAll());
    }

    public void saveBug(Bug bug) {
        bugService.save(bug);
        loadBugs();
        view.clearForm();
    }

    public void deleteBug(Bug bug) {
        if (bug != null) {
            bugService.delete(bug.getId());
            loadBugs();
        }
    }



}

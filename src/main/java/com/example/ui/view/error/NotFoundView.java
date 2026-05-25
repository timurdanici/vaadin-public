package com.example.ui.view.error;

import com.example.ui.view.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.HasErrorParameter;
import com.vaadin.flow.router.NotFoundException;
import com.vaadin.flow.router.ParentLayout;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import jakarta.servlet.http.HttpServletResponse;

@ParentLayout(MainLayout.class)
@AnonymousAllowed
public class NotFoundView extends VerticalLayout implements HasErrorParameter<NotFoundException> {

    public NotFoundView() {
        setSizeFull();
        setJustifyContentMode(JustifyContentMode.CENTER);
        setAlignItems(Alignment.CENTER);
        getStyle().set("background", "#f8fafc");

        H1 header = new H1("404 - Page Not Found");
        header.getStyle().set("color", "#1e293b");

        Paragraph desc = new Paragraph("The page you are looking for does not exist or has been moved.");
        desc.getStyle().set("color", "var(--lumo-secondary-text-color)");

        Button goHome = new Button("Go to Feed", VaadinIcon.HOME.create(), e -> {
            getUI().ifPresent(ui -> ui.navigate(""));
        });
        goHome.getStyle().set("background", "linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%)").set("color", "white");

        add(header, desc, goHome);
    }

    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<NotFoundException> parameter) {
        return 404;
    }
}
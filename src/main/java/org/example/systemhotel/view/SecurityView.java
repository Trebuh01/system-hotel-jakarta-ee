package org.example.systemhotel.view;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import jakarta.faces.context.FacesContext;

@Named("securityView")
@RequestScoped
public class SecurityView {

    @Inject
    private SecurityContext securityContext;

    @Inject
    private FacesContext facesContext;

    public boolean isLoggedIn() {
        return securityContext.getCallerPrincipal() != null;
    }

    public String getUsername() {
        return isLoggedIn() ? securityContext.getCallerPrincipal().getName() : null;
    }

    public boolean isAdmin() {
        return securityContext.isCallerInRole("admin");
    }

    public boolean isUser() {
        return securityContext.isCallerInRole("user");
    }
    public String getHeaderImage() {
        String lang = facesContext.getViewRoot().getLocale().getLanguage();
        if ("en".equalsIgnoreCase(lang)) {
            return "images/header_en.jpg";
        } else {
            return "images/header_pl.jpg";
        }
    }
}

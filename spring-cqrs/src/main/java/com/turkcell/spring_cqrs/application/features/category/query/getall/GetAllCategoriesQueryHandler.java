package com.turkcell.spring_cqrs.application.features.category.query.getall;

import java.nio.file.AccessDeniedException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.turkcell.spring_cqrs.core.exception.AuthorizationException;
import com.turkcell.spring_cqrs.core.mediator.cqrs.QueryHandler;
import com.turkcell.spring_cqrs.core.security.context.UserContext;
import com.turkcell.spring_cqrs.domain.Category;
import com.turkcell.spring_cqrs.persistence.repository.CategoryRepository;

@Component
public class GetAllCategoriesQueryHandler implements QueryHandler<GetAllCategoriesQuery, Page<GetAllCategoriesResponse>>
{
    private final CategoryRepository categoryRepository;
    private final UserContext userContext;

    public GetAllCategoriesQueryHandler(CategoryRepository categoryRepository, UserContext userContext) {
        this.categoryRepository = categoryRepository;
        this.userContext = userContext;
    }



    @Override
    public Page<GetAllCategoriesResponse> handle(GetAllCategoriesQuery query) {

        boolean deneme = userContext.hasRole("USER");
        boolean deneme2 = userContext.hasRole("ADMIN");
        System.out.println("AAAAAAAAAAAAAAA  "+ deneme +" "+ deneme2);

        if (!userContext.hasRole("USER") && !userContext.hasRole("ADMIN")) {
            throw new AuthorizationException("Bu işlemi yapmaya yetkiniz yok!");
        }

        // Hibernate sana sağladığı bir özellik.
        Pageable pageable = PageRequest.of(query.pageNumber(), query.pageSize());

        
        Page<Category> categories = categoryRepository.findAll(pageable);

        return categories.map(category -> new GetAllCategoriesResponse(category.getId(), category.getName()));
    }

}

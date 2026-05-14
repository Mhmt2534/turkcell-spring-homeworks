package com.turkcell.spring_cqrs.application.features.category.command.create;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.turkcell.spring_cqrs.application.features.category.mapper.CategoryMapper;
import com.turkcell.spring_cqrs.application.features.category.rule.CategoryBusinessRules;
import com.turkcell.spring_cqrs.core.exception.AuthorizationException;
import com.turkcell.spring_cqrs.core.mediator.cqrs.CommandHandler;
import com.turkcell.spring_cqrs.core.security.context.UserContext;
import com.turkcell.spring_cqrs.domain.Category;
import com.turkcell.spring_cqrs.persistence.repository.CategoryRepository;

@Component
public class CreateCategoryCommandHandler implements CommandHandler<CreateCategoryCommand, CreatedCategoryResponse> {

    private final CategoryRepository categoryRepository;
    private final CategoryBusinessRules categoryBusinessRules;
    private final CategoryMapper categoryMapper;
    private final UserContext userContext;
    public CreateCategoryCommandHandler(CategoryRepository categoryRepository, 
        CategoryBusinessRules categoryBusinessRules,
        CategoryMapper categoryMapper, UserContext userContext) {
        this.categoryRepository = categoryRepository;
        this.categoryBusinessRules = categoryBusinessRules;
        this.categoryMapper = categoryMapper;
        this.userContext = userContext;
    }



    @Override
    public CreatedCategoryResponse handle(CreateCategoryCommand command) {

        if (!userContext.hasRole("ADMIN")) {
            throw new AuthorizationException("Bu işlemi yapmaya yetkiniz yok!");
        }
        
         categoryBusinessRules.categoryWithSameNameMustNotExist(command.name());

        Category category = categoryMapper.categoryFromCreateCommand(command);


        categoryRepository.save(category);

        return categoryMapper.createdCategoryResponseFromCategory(category);
    }

}


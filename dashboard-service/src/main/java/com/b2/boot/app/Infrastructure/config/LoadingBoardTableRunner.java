package com.b2.boot.app.Infrastructure.config;

import com.b2.boot.app.Infrastructure.utils.AdvancedFilterUtil;
import com.b2.boot.app.Infrastructure.annotations.BoardField;
import com.b2.boot.app.Infrastructure.annotations.BoardTable;
import com.google.common.base.CaseFormat;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
import org.reflections.util.ConfigurationBuilder;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Configuration
public class LoadingBoardTableRunner implements ApplicationRunner {
    @Override
    public void run(ApplicationArguments args) {
        Reflections reflections = new Reflections(new ConfigurationBuilder()
                .forPackage("com.bee.dashboard.domain",this.getClass().getClassLoader())
                .addScanners(Scanners.TypesAnnotated));
        Set<Class<?>> handleTables = reflections.getTypesAnnotatedWith(BoardTable.class);
        for (Class<?> handleTable : handleTables) {
            BoardTable boardTable = handleTable.getAnnotation(BoardTable.class);
            String tableName = handleTable.getSimpleName().toLowerCase();
            if (StringUtils.hasText(boardTable.value())) {
                tableName = boardTable.value();
            }
            List<AdvancedFilterUtil.TabField> fields = new ArrayList<>();
            for (Field field : handleTable.getDeclaredFields()) {
                field.setAccessible(true);
                if (!field.isAnnotationPresent(BoardField.class)) {
                    continue;
                }
                BoardField boardField = field.getAnnotation(BoardField.class);
                String fieldName = StringUtils.hasText(boardField.value()) ? boardField.value() : CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, field.getName());
                String fieldTitle = StringUtils.hasText(boardField.name()) ? boardField.name() : fieldName;
                String fieldType = field.getType().getSimpleName().toLowerCase();
                if (Number.class.isAssignableFrom(field.getType())) {
                    fieldType = "number";
                }
                AdvancedFilterUtil.TabField tabField = new AdvancedFilterUtil.TabField();
                tabField.setName(fieldName);
                tabField.setTitle(fieldTitle);
                tabField.setType(fieldType);
                tabField.setQuery(boardField.query());
                fields.add(tabField);
            }
            AdvancedFilterUtil.putTable(tableName,fields);
        }
    }
}

package com.b2.boot.app.Infrastructure.utils;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bee.core.domain.B2Exception;
import com.b2.boot.app.domain.missions.po.Mission;
import com.b2.boot.app.Infrastructure.annotations.BoardTable;
import com.b2.boot.app.Infrastructure.dto.BoardDTO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.Named;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public class AdvancedFilterUtil {

    private static final Map<String, HashSet<String>> optionMap = new HashMap<>();
    private static final Map<String, List<TabField>> tableMap = new HashMap<>();

    static {
        HashSet<String> stringHashSet = new HashSet<>(Arrays.asList("eq", "ne", "in", "nin", "null", "notnull"));
        optionMap.put("string", stringHashSet);
        HashSet<String> numberHashSet = new HashSet<>(Arrays.asList("gt", "lt", "ge", "le", "eq", "ne", "in", "nin", "null", "notnull"));
        optionMap.put("number", numberHashSet);
        HashSet<String> dateHashSet = new HashSet<>(Arrays.asList("eq", "gt", "lt", "null", "notnull"));
        optionMap.put("date", dateHashSet);
    }


    public static void putTable(String table, List<TabField> fields) {
        tableMap.put(table, fields);
    }

    public static boolean isTab(String tab) {
        return tableMap.containsKey(tab);
    }

    @Named("field2String")
    public static String field2String(List<BoardDTO.BoardField> boardFields) {
        if (boardFields.isEmpty()) {
            return "*";
        }
        Map<String, String> tabFields = tabFields(Mission.class);
        return boardFields.stream().map(r -> {
            validWidth(r.getWidth());
            validField(r.getField(), tabFields.keySet());
            return r.getField() + "#" + r.getTitle() + "#" + r.getWidth();
        }).collect(Collectors.joining("&"));
    }

    @Named("string2Field")
    public static List<BoardDTO.BoardField> string2Field(String fields) {
        if ("*".equals(fields)) {
            return new ArrayList<>();
        }
        return Arrays.stream(fields.split("&")).map(r -> {
            String[] field = r.split("#");
            BoardDTO.BoardField boardField = new BoardDTO.BoardField();
            boardField.setField(field[0]);
            boardField.setTitle(field[1]);
            boardField.setWidth(field[2]);
            return boardField;
        }).collect(Collectors.toList());
    }

    @Named("express2String")
    public static String express2String(BoardDTO.BoardExpress express) {
        String comb = express.getComb();
        if (!"and".equals(comb) && !"or".equals(comb)) {
            throw new B2Exception("解析异常");
        }
        String joinChar = "and".equals(comb) ? "&" : "|";
        Map<String, String> tabFields = tabFields(Mission.class);
        return express.getExpresses().stream().map(r -> {
            validFieldAndOpt(r.getField(), r.getOpt(), tabFields);
            validValue(r.getValue());
            return r.getField() + "#" + r.getOpt() + "#" + r.getValue();
        }).collect(Collectors.joining(joinChar));
    }

    @Named("string2Express")
    public static BoardDTO.BoardExpress string2Express(String express) {
        List<String> expresses = new ArrayList<>();
        if (express.contains("&")) {
            expresses = Arrays.asList(express.split("&"));
        } else if (express.contains("|")) {
            expresses = Arrays.asList(express.split("\\|"));
        } else {
            expresses.add(express);
        }
        if (expresses.size() == 1) {
            BoardDTO.BoardExpress.BoardExpressItem boardExpressItem = parse2BoardExpressItem(express);
            BoardDTO.BoardExpress boardExpress = new BoardDTO.BoardExpress();
            boardExpress.setComb("and");
            boardExpress.setExpresses(List.of(boardExpressItem));
            return boardExpress;
        }
        List<BoardDTO.BoardExpress.BoardExpressItem> boardExpressItems = expresses.stream().map(r -> parse2BoardExpressItem(express)).collect(Collectors.toList());
        BoardDTO.BoardExpress boardExpress = new BoardDTO.BoardExpress();
        boardExpress.setComb(express.contains("&") ? "and" : "or");
        boardExpress.setExpresses(boardExpressItems);
        return boardExpress;
    }

    @Named("orderBy2String")
    public static String orderBy2String(List<BoardDTO.BoardOrderBy> orderBys) {
        if (orderBys == null || orderBys.isEmpty()) {
            return "create_time";
        }
        return orderBys.stream().map(r -> r.getField() + "#" + (r.getAsc() ? "ASC" : "DESC")).collect(Collectors.joining("&"));
    }

    @Named("string2OrderBy")
    public static List<BoardDTO.BoardOrderBy> string2OrderBy(String orderBy) {
        if (!StringUtils.hasText(orderBy)) {
            return new ArrayList<>();
        }
        return Arrays.stream(orderBy.split("&")).map(r -> {
            String[] order = r.split("#");
            BoardDTO.BoardOrderBy boardOrderBy = new BoardDTO.BoardOrderBy();
            boardOrderBy.setField(order[0]);
            boardOrderBy.setAsc("asc".equalsIgnoreCase(order[1]));
            return boardOrderBy;
        }).collect(Collectors.toList());
    }


    // 存在value的sql注入问题,后期改写
//    public static String parse2Sql(String tabName,BoardDTO.BoardExpress express, String groupBy, List<BoardDTO.BoardOrderBy> orderBys) {
//        StringBuilder whereBuilder = new StringBuilder(" WHERE ");
//        StringBuilder orderByBuilder = new StringBuilder();
//        if (express != null && express.getExpresses() != null && !express.getExpresses().isEmpty()) {
//            boolean isOr = "or".equals(express.getComb());
//            List<String> conditions = new ArrayList<>();
//            QueryWrapper<Mission> queryWrapper = new QueryWrapper<>();
//            for (BoardDTO.BoardExpress.BoardExpressItem item : express.getExpresses()) {
//                String field = item.getField();
//                String opt = item.getOpt().toLowerCase();
//                String value = item.getValue();
//                switch (opt) {
//                    case "gt":
//                        conditions.add(field + " > '" + value + "'");
//                        break;
//                    case "lt":
//                        conditions.add(field + " < '" + value + "'");
//                        break;
//                    case "ge":
//                        conditions.add(field + " >= '" + value + "'");
//                        break;
//                    case "le":
//                        conditions.add(field + " <= '" + value + "'");
//                        break;
//                    case "eq":
//                        conditions.add(field + " = '" + value + "'");
//                        break;
//                    case "in":
//                        conditions.add(field + " IN (" + parseList(value) + ")");
//                        break;
//                    case "null":
//                        conditions.add(field + " IS NULL");
//                        break;
//                    case "ne":
//                        conditions.add(field + " <> '" + value + "'");
//                        break;
//                    case "nin":
//                        conditions.add(field + " NOT IN (" + parseList(value) + ")");
//                        break;
//                    case "notnull":
//                        conditions.add(field + " IS NOT NULL");
////                        break;
//                    default:
//                        throw new IllegalArgumentException("不支持此操作");
//                }
//            }
//            whereBuilder.append(String.join(" AND ", conditions));
//        }
//        if (StringUtils.hasText(groupBy)) {
//            validField(groupBy, tabFields(Mission.class).keySet());
//            whereBuilder.append("GROUP BY ").append(groupBy);
//        }
//        if (!CollectionUtils.isEmpty(orderBys)) {
//            orderByBuilder.append("ORDER BY ");
//            List<String> orderList = new ArrayList<>();
//            for (BoardDTO.BoardOrderBy order : orderBys) {
//                String direction = order.getAsc() ? "ASC" : "DESC";
//                orderList.add(order.getField() + " " + direction);
//            }
//            orderByBuilder.append(String.join(", ", orderList));
//        }
//
//        return "SELECT * FROM " + tabName +  " "  + whereBuilder + " " + orderByBuilder;
//    }

    public static <T> QueryWrapper<T> parse2QueryWrapper(Class<T> clazz, List<BoardDTO.BoardField> queryFields, BoardDTO.BoardExpress express, List<BoardDTO.BoardOrderBy> orderBys) {
        QueryWrapper<T> queryWrapper = new QueryWrapper<>();
        if (!queryFields.isEmpty()) {
            String[] selects = queryFields.stream().map(BoardDTO.BoardField::getField).toArray(String[]::new);
            queryWrapper.select(selects);
        }
        if (express != null && express.getExpresses() != null && !express.getExpresses().isEmpty()) {
            boolean isOr = "or".equals(express.getComb());
            for (BoardDTO.BoardExpress.BoardExpressItem item : express.getExpresses()) {
                String field = item.getField();
                String opt = item.getOpt().toLowerCase();
                String value = item.getValue();
                switch (opt) {
                    case "gt":
                        queryWrapper.or(isOr).gt(field, value);
                        break;
                    case "lt":
                        queryWrapper.or(isOr).lt(field, value);
                        break;
                    case "ge":
                        queryWrapper.or(isOr).ge(field, value);
                        break;
                    case "le":
                        queryWrapper.or(isOr).le(field, value);
                        break;
                    case "eq":
                        queryWrapper.or(isOr).eq(field, value);
                        break;
                    case "in":
                        queryWrapper.or(isOr).in(field, parseList(value));
                        break;
                    case "null":
                        queryWrapper.or(isOr).isNull(field);
                        break;
                    case "ne":
                        queryWrapper.or(isOr).ne(field, value);
                        break;
                    case "nin":
                        queryWrapper.or(isOr).notIn(field, parseList(value));
                        break;
                    case "notnull":
                        queryWrapper.or(isOr).isNotNull(field);
                        break;
                    default:
                        throw new IllegalArgumentException("不支持此操作");
                }
            }
        }
        if (!CollectionUtils.isEmpty(orderBys)) {
            for (BoardDTO.BoardOrderBy order : orderBys) {
                queryWrapper.orderBy(true, order.getAsc(), order.getField());
            }
        }

        return queryWrapper;
    }


    private static BoardDTO.BoardExpress.BoardExpressItem parse2BoardExpressItem(String express) {
        String[] expressItem = express.split("#");
        BoardDTO.BoardExpress.BoardExpressItem boardExpressItem = new BoardDTO.BoardExpress.BoardExpressItem();
        boardExpressItem.setField(expressItem[0]);
        boardExpressItem.setOpt(expressItem[1]);
        boardExpressItem.setValue(expressItem[2]);
        return boardExpressItem;
    }

    private static Map<String, String> tabFields(Class<?> clazz) {
        BoardTable boardTable = clazz.getAnnotation(BoardTable.class);
        if (boardTable == null) {
            throw new B2Exception("当前视图不支持高级查询");
        }
        String tabName = StringUtils.hasText(boardTable.value()) ? boardTable.value() : clazz.getSimpleName().toLowerCase();
        List<TabField> tabFields = tableMap.getOrDefault(tabName, new ArrayList<>());
        Map<String, String> queryFieldsMap = tabFields.stream().filter(r -> Boolean.TRUE.equals(r.getQuery())).collect(Collectors.toMap(TabField::getName, TabField::getType));
        if (queryFieldsMap.isEmpty()) {
            throw new B2Exception("解析异常，未识别到查询字段");
        }
        return queryFieldsMap;
    }


    private static void validField(String field, Set<String> fields) {
        if (!fields.contains(field)) {
            throw new B2Exception("视图参数校验异常");
        }
    }

    private static void validFieldAndOpt(String field, String opt, Map<String, String> fields) {
        String fieldType = fields.getOrDefault(field, null);
        if (fieldType == null) {
            throw new B2Exception("视图参数校验异常");
        }
        HashSet<String> optArray = optionMap.getOrDefault(fieldType, null);
        if (optArray == null || !optArray.contains(opt)) {
            throw new B2Exception("视图参数校验异常");
        }
    }

    private static void validWidth(String width) {
        if ("auto".equals(width)) {
            return;
        }
        try {
            Integer.parseInt(width);
        } catch (NumberFormatException e) {
            log.error("视图参数校验异常：{}", width);
            throw new B2Exception("视图参数校验异常");
        } catch (Exception e) {
            log.error("服务器错误：", e);
            throw new B2Exception("服务器错误");
        }
    }

    private static void validValue(String value) {
        if (value.contains("&") || value.contains("|")) {
            throw new B2Exception("检测到非法字符");
        }
    }

    private static String parseList(String value) {
        return Arrays.stream(value.split("#"))
                .map(v -> "'" + v.trim() + "'")
                .collect(Collectors.joining(", "));
    }

    @Data
    public static class TabField {
        private String title;
        private String name;
        private String type;
        private Boolean query;
    }
}

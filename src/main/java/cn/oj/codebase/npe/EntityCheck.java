package cn.oj.codebase.npe;

import java.util.Optional;

/**
 * @author 郑剑锋
 * @version 1.0.0
 * @ClassName EntityCheck.java
 * @Description TODO
 * @createTime 2021年11月16日 16:16:00
 */
public class EntityCheck {
    public static void main(String[] args) {
        User user = null;
        String actualName = Optional.ofNullable(user).map(User::actualName).orElse(null);
        System.out.println(actualName);
    }

    private record User(String actualName) {
    }
}

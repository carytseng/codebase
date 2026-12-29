package cn.oj.codebase.join.config;

import cn.oj.codebase.join.entity.BaseEntity;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

@Component
public class JoinAuditHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        if (metaObject.getOriginalObject() instanceof BaseEntity entity) {
            entity.setCreateBy("admin");
            entity.setUpdateBy("admin");
            entity.setDelFlag(0);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        if (metaObject.getOriginalObject() instanceof BaseEntity entity) {
            entity.setUpdateBy("admin");
        }
    }
}

package cn.oj.codebase.easyrule.service;

import cn.oj.codebase.easyrule.PackageWorker;
import cn.oj.codebase.easyrule.SpBeanRule;
import cn.oj.codebase.easyrule.entity.RuleEntity;
import cn.oj.codebase.easyrule.entity.RulePackage;
import cn.oj.codebase.easyrule.listener.RuleExecuteListener;
import cn.oj.codebase.easyrule.listener.RulePackageListener;
import cn.oj.codebase.easyrule.mapper.RuleMapper;
import cn.oj.codebase.easyrule.mapper.RulePackageMapper;
import cn.oj.codebase.util.SpringContextUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rule;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.RulesEngineParameters;
import org.jeasy.rules.core.DefaultRulesEngine;
import org.jeasy.rules.mvel.MVELRule;
import org.jeasy.rules.spel.SpELRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.rmi.ServerException;
import java.util.List;

/**
 * @author rwe
 * @version 创建时间：2021年4月27日 下午1:53:07 类说明
 */

@Service
public class RuleService {

	@Autowired
	RuleMapper ruleMapper;

	@Autowired
	RulePackageMapper rulePackageMapper;

	
	@Autowired
	RuleExecutor ruleExcutor;
	
	@Autowired
	RulePackageListener rulePackageListener;
	
	@Autowired
	RuleExecuteListener ruleExecuteListener;

	public String submit(String sourceId, String packageCode, String json) throws ServerException {
		PackageWorker worker = getWorker(sourceId, packageCode, json);
		return ruleExcutor.excute(worker);
	}

	private PackageWorker getWorker(String sourceId, String packageCode, String json) throws ServerException {
		RulePackage pack = rulePackageMapper.selectById(packageCode);
		if (pack == null) {
		//	throw new ApiException();
		}
		RulesEngineParameters parameters = new RulesEngineParameters().priorityThreshold(pack.getRulePriorityThreshold())
				.skipOnFirstAppliedRule(pack.getSkipOnFirstAppliedRule()).skipOnFirstFailedRule(pack.getSkipOnFirstFailedRule())
				.skipOnFirstNonTriggeredRule(pack.getSkipOnFirstNonTriggeredRule());

		DefaultRulesEngine rulesEngine = new DefaultRulesEngine(parameters);
		rulePackageListener.setPack(pack);
		rulePackageListener.setSourceId(sourceId);
		rulesEngine.registerRulesEngineListener(rulePackageListener);
		rulesEngine.registerRuleListener(ruleExecuteListener);
		
		JSONObject o = JSON.parseObject(json);
		Facts facts = new Facts();
		o.forEach(facts::put);

		Rules rules = new Rules();
		List<String> tactics = pack.getTactics();
		if (tactics == null || tactics.isEmpty()) {
			throw new ServerException("规则集中没有定义规则");
		}
		List<RuleEntity> ruleEntities = ruleMapper
				.selectList(Wrappers.<RuleEntity>lambdaQuery().in(RuleEntity::getCode, tactics));
		Object[] configuredRules = ruleEntities.stream()
				.map(entity -> buildRule(entity, tactics.indexOf(entity.getCode())))
				.toArray();
		rules.register(configuredRules);

		return new PackageWorker(rulesEngine, facts, rules);
	}

	private Rule buildRule(RuleEntity entity, int priority) {
		List<String> actions = entity.getAction();
		if (actions == null || actions.isEmpty()) {
			return EMPTY_RULE;
		}
		String name = entity.getName();
		String desc = entity.getDescription();
		String condition = entity.getExpression();

		return switch (entity.getType()) {
			case CODE -> {
				Object bean = SpringContextUtils.getBeanById(actions.getFirst());
				yield new SpBeanRule(bean).name(name).description(desc).priority(priority);
			}
			case SPEL -> {
				SpELRule spel = new SpELRule().name(name).description(desc).priority(priority).when(condition);
				for (String action : actions) {
					spel = spel.then(action);
				}
				yield spel;
			}
			case MVEL -> {
				MVELRule mvel = new MVELRule().name(name).description(desc).priority(priority).when(condition);
				for (String action : actions) {
					mvel = mvel.then(action);
				}
				yield mvel;
			}
			case GROUP -> EMPTY_RULE;
		};
	}

	private static final Rule EMPTY_RULE = new Rule() {

		@Override
		public int compareTo(Rule o) {
			return 0;
		}

		@Override
		public boolean evaluate(Facts facts) {
			return true;
		}

		@Override
		public void execute(Facts facts) throws Exception {

		}

	};

}

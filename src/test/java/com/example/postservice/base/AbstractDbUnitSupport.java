package com.example.postservice.base;

import com.example.postservice.config.DbUnitNullDataReplaceSetLoader;
import com.github.springtestdbunit.DbUnitTestExecutionListener;
import com.github.springtestdbunit.annotation.DbUnitConfiguration;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;

@TestExecutionListeners(value = {
        DependencyInjectionTestExecutionListener.class,
        DbUnitTestExecutionListener.class
}, mergeMode = TestExecutionListeners.MergeMode.MERGE_WITH_DEFAULTS)
@DbUnitConfiguration(databaseConnection = "dbunitDatabaseConnection",
        dataSetLoader = DbUnitNullDataReplaceSetLoader.class)
public abstract class AbstractDbUnitSupport {

}

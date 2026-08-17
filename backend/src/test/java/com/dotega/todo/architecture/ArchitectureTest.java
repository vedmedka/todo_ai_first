package com.dotega.todo.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.dotega.todo.TodoApplication;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packagesOf = TodoApplication.class, importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {
  @ArchTest
  static final ArchRule controllers_do_not_depend_on_persistence =
      noClasses().that().resideInAPackage("..web..")
          .should().dependOnClassesThat().resideInAPackage("..persistence..");

  @ArchTest
  static final ArchRule todo_application_does_not_depend_on_web =
      noClasses().that().resideInAPackage("..application..")
          .should().dependOnClassesThat().resideInAPackage("..web..");
}

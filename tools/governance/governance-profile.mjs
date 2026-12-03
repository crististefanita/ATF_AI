// Project subjects, native case identities and rendering inventories are local policy.
const registration = 'com.ui.tests.RegistrationTests';
const account = 'com.ui.tests.AccountAuthenticatedAreaTests';
const profile = 'com.ui.tests.ProfileContactAddressMemoryTests';
const item = (className, methodName, validations) => Object.freeze({className, methodName, validations:Object.freeze(validations)});
const contact = ['Validate profile phone', 'Validate profile street'];
const address = ['Validate profile postal code', 'Validate profile city', 'Validate profile state', 'Validate profile country'];
const retainedUiE2eInventory = Object.freeze([
  item(registration, 'positive_registration_redirects_to_login', ['Validate registration redirects to login']),
  item(registration, 'negative_missing_required_fields_shows_error', ['Validate registration form remains open', 'Validate registration error is present']),
  item(registration, 'negative_invalid_email_should_fail', ['Validate registration form remains open', 'Validate Any error message container']),
  item(registration, 'negative_duplicate_email_should_fail', ['Validate registration redirects to login', 'Validate registration form remains open', 'Validate duplicate email is rejected']),
  item(registration, 'negative_weak_password_should_show_validation_message', ['Validate registration form remains open', 'Validate Password validation message']),
  item(registration, 'negative_phone_with_letters_should_fail', ['Validate registration form remains open', 'Validate Phone validation message']),
  item(account, 'accountOverviewIsVisibleAfterLogin', ['Validate account page title']),
  item(account, 'accountProfileAreaIsReachable', ['Validate profile page title']),
  item(account, 'accountFavoritesAreaIsReachable', ['Validate account area page title']),
  item(account, 'accountInvoicesAreaIsReachable', ['Validate account area page title']),
  item(account, 'accountMessagesAreaIsReachable', ['Validate account area page title']),
  item(profile, 'profileKeepsRegisteredPhone', contact),
  item(profile, 'profileKeepsRegisteredStreet', contact),
  item(profile, 'profileKeepsRegisteredPostalCode', address),
  item(profile, 'profileKeepsRegisteredCityAndState', address),
  item(profile, 'profileKeepsRegisteredCountryCode', address)
]);

const uiProfile=Object.freeze({inventory:retainedUiE2eInventory,classes:{registration,account,profile},testRoot:'atf-tests/src/test/java/',validationNames:['RegistrationValidation','ProfileAccountValidation'],owner:'docs/testing/Testing.md#existing-product-e2e-audit',recheck:'node tools/verify-ui-e2e-audit.mjs --source <source.json> --xml <TEST-TestSuite.xml> --html <extent.html> --capture <native-dom.json>',
  nativeConfiguration(entry,{registration,account,profile,baseClass}){
    const regular=[registration,account,profile].includes(entry.className)&&['setUp','tearDown'].includes(entry.methodName);
    return regular||entry.className===baseClass&&['setUp','tearDown'].includes(entry.methodName)
      ||entry.className===registration&&entry.methodName==='before'
      ||[account,profile].includes(entry.className)&&entry.methodName==='createCustomerProfile';
  },
  map(source){
  const historical=Array.isArray(source.selectedClasses)&&source.selectedClasses.some(name=>name.startsWith('com.ai.'));
  const previous=Array.isArray(source.selectedClasses)&&source.selectedClasses.includes('com.atf.ui.RegistrationTests');
  const subjectClass=name=>name==='com.ui.tests.RegistrationTests'
    ?historical?'com.ai.atf.ui.RegistrationTests':previous?'com.atf.ui.RegistrationTests':name
    :historical?name.replace(/^com\.ui\./,'com.ai.ui.'):name;
  const registration=subjectClass('com.ui.tests.RegistrationTests'),account=subjectClass('com.ui.tests.AccountAuthenticatedAreaTests'),profile=subjectClass('com.ui.tests.ProfileContactAddressMemoryTests');
  const baseClass=historical?'com.ai.ui.core.runtime.BaseTestUI':'com.ui.runtime.BaseTestUI';
    return {registration,account,profile,baseClass,subjectClass,historical};
  },
  validationOwners(name,historical){
    const owners=['com/ui','com/ai/ui'].flatMap(namespace=>['main','test'].map(tree=>'atf-tests/src/'+tree+'/java/'+namespace+'/support/validation/'+name+'.java'));
    const expectedNamespace=historical?'/java/com/ai/ui/':'/java/com/ui/';
    return {owners,expectedNamespace};
  },
  phases({navigation,typed,clicked}){
    return [
      ['registration navigation',step=>navigation(step,'/auth/register')],
      ['registration email action',step=>typed(step,'Email address')],
      ['registration password action',step=>typed(step,'Password')],
      ['registration submission',step=>clicked(step,'Register')],
      ['login email action',step=>typed(step,'Email address')],
      ['login password action',step=>typed(step,'Password')],
      ['login submission',step=>clicked(step,'Login')],
      ['profile navigation',step=>navigation(step,'/account/profile')]
    ];
  }
});

export const projectToolProfile=Object.freeze({publication:Object.freeze({evidenceDirectories:Object.freeze(["runs"]),repairHint:"Keep only Extent readers and their required assets under reports/current. Preserve native test and tool evidence in its run bundle. Keep Atlas and review history in the external evidence archive."}),ui:uiProfile,readme:Object.freeze({modules:['atf-core','atf-api','atf-playwright','atf-selenium','atf-reporting','atf-governance','atf-tests'],editions:['EN','RO'],widths:[1000,1440],packageDisclosureExemptions:['EN-atf-tests','RO-atf-tests'],owner:'docs/governance/Code_And_Documentation_Policy.md#module-diagram-rendering'}),rendering:Object.freeze({conciseWidths:[900,1440,1920],atlasWidths:[900,1440]}),diagnostic:Object.freeze({owner:'atf-atlas/Report_Contract.md',recheck:"node --test tools/atlas/calibration/atlas-question-style.test.mjs tools/atlas/reader/atlas-reading.test.mjs tools/atlas/calibration/atlas-fit.test.mjs tools/atlas/analysis/atlas-semantics.test.mjs tools/atlas/calibration/atlas-calibration.test.mjs tools/atlas/reader/atlas-reader.test.mjs tools/atlas/reader/atlas-reader-graphs.test.mjs tools/atlas/calibration/atlas-reference.test.mjs tools/verify-atlas.test.mjs tools/atlas/publication/atlas-report.test.mjs tools/atlas/reader/atlas-presentation.test.mjs tools/atlas/analysis/atlas-knowledge.test.mjs tools/atlas/publication/atlas-bundle.test.mjs tools/atlas/publication/atlas-execution.test.mjs tools/atlas/analysis/atlas-understanding.test.mjs tools/atlas/analysis/atlas-behavior.test.mjs"})});

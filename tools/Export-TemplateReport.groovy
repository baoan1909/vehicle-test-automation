import qa.TemplateReport

// Run this script with the Katalon SDK, or call qa.TemplateReport.exportLatestSuite from a TC.
String source=System.getProperty('qa.junit')
String output=System.getProperty('qa.output')
def report=source ? TemplateReport.exportJUnit(new File(source),new File(output ?: new File(source).parent+'/TemplateReport')) : new TemplateReport().exportLatestSuite()
println('TEMPLATE_EXPORT_COMPLETE count='+report.count+' statuses='+report.statusCounts)
println('CSV='+report.csv)
println('PDF='+report.pdf)
if(report.latestPdf) println('CUSTOM_LAYOUT_PDF='+report.latestPdf)

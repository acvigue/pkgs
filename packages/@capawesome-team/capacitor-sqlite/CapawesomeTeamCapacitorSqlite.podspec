require 'json'

package = JSON.parse(File.read(File.join(__dir__, 'package.json')))

Pod::Spec.new do |s|
  s.name = 'CapawesomeTeamCapacitorSqlite'
  s.version = package['version']
  s.summary = package['description']
  s.license = package['license']
  s.homepage = package['repository']['url']
  s.author = package['author']
  s.source = { :git => package['repository']['url'], :tag => s.version.to_s }
  s.source_files = 'ios/Plugin/**/*.{swift,h,m,c,cc,mm,cpp}'
  s.ios.deployment_target = '15.0'
  s.dependency 'Capacitor'
  s.swift_version = '5.1'
  s.static_framework = true
  s.default_subspec = 'Default'

  s.subspec 'Default' do |ss|
    # Prevent the subspecs from being used automatically
  end

  s.subspec 'Plain' do |ss|
    ss.dependency 'SQLite.swift', '~> 0.15.5'
  end

  s.subspec 'SQLCipher' do |ss|
    ss.xcconfig = { 'OTHER_SWIFT_FLAGS' => '$(inherited) -DCAPAWESOME_INCLUDE_SQLCIPHER' }
    ss.dependency 'SQLite.swift/SQLCipher', '~> 0.15.5'
  end
end

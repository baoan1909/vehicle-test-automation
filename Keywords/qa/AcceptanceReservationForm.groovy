package qa

class AcceptanceReservationForm {
    static Map findAvailableOption(boolean simulatedPayment = false) {
        List lots = Support.list('anonymous','/public/parking-lots').findAll { it.status == 'ACTIVE' }
        for (Map lot : lots) {
            String typesPath = '/public/pricing/vehicle-types?' + Support.query([parkingLotId:lot.parkingLotId])
            for (Map vehicle : Support.list('anonymous', typesPath)) {
                String query = Support.query([parkingLotId:lot.parkingLotId,vehicleTypeId:vehicle.vehicleTypeId])
                List options = Support.list('anonymous','/public/parking/reservations/options?' + query)
                Map zone = (Map)options.find {
                    it.available > 0 && (it.trackingMode == 'CAPACITY' || it.spaces) &&
                        (!simulatedPayment || it.prepaidAmount < 10000)
                }
                if (zone) {
                    return [lotId:lot.parkingLotId,zoneName:zone.zoneName,vehicleName:vehicle.name,
                        spaceCode:zone.trackingMode == 'SPACE' ? zone.spaces.first().code : null]
                }
            }
        }
        throw new PreconditionMissing('Không có vị trí hoặc suất còn trống tại bãi công khai để kiểm tra biểu mẫu.')
    }

    static String optionButton(String match) {
        return '//button[contains(concat(" ",normalize-space(@class)," ")," vm-select-menu-option ") and ' +
            '(.//span[' + match + '])]'
    }

    static String availableSpace(String label) {
        String exact = Support.JSON.toJson(label)
        String live = Support.JSON.toJson(label + ' — ')
        String unnamed = Support.JSON.toJson(label + ' (')
        return '//button[normalize-space(.)=' + exact + '] | //*[@aria-label="Khung vẽ sơ đồ bãi xe"]' +
            '//*[local-name()="title"][starts-with(text(),' + live + ') or starts-with(text(),' + unnamed + ')]/parent::*'
    }
}

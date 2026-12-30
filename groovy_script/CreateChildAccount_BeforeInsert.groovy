if(BillToCustomer_c!=null && StoreNumber_c!=null)
{
def POST_param = []
def value = ParentEndUser_c
def lastValue = ''

if (value != null && value.contains('/')) {
    lastValue = value.tokenize('/').last()
} else {
    lastValue = value
}

println("Last Value:   "+lastValue)
def billToNum='M2M-'+BillToCustomer_c
def AccPartyIdValue=''
println("billToNum:   "+billToNum)

def vo1 =newView('OrganizationProfile')              
def vc1=newViewCriteria(vo1)              
def vc1r=vc1.createRow()
              
def vc1il1=vc1r.ensureCriteriaItem('PartyNumber')              
vc1il1.setOperator('=')              
vc1il1.setValue(billToNum)
              
vc1.insertRow(vc1r)              
vo1.appendViewCriteria(vc1)              
vo1.executeQuery()  
            
def count1=vo1.getEstimatedRowCount()              
if(count1>0)              
{ 
  def row=vo1.next()
   AccPartyIdValue=row.PartyId          
}

println("AccPartyIdValue:  "+AccPartyIdValue)
println("StoreNumber:   "+StoreNumber_c)

def AccExist='No'
def vo12 =newView('OrganizationProfile')              
def vc12=newViewCriteria(vo12)              
def vc1r2=vc12.createRow()
              
def vc1il12=vc1r2.ensureCriteriaItem('Store_c')              
vc1il12.setOperator('=')              
vc1il12.setValue(StoreNumber_c)
              
vc12.insertRow(vc1r2)              
vo12.appendViewCriteria(vc12)
vo12.executeQuery()  
def ParentAccValue           
def count12=vo12.getEstimatedRowCount()              
while(vo12.hasNext())              
{ 
  def row=vo12.next()
   ParentAccValue=row.ParentAccount_Id_c
   if(AccPartyIdValue==ParentAccValue)
   {
     AccExist='Yes'
   }
}
println("AccExist:   "+AccExist)

def countryMap = [
    "United States":"US","Canada":"CA","United Kingdom":"GB","Puerto Rico":"PR","Belize":"BZ","Afghanistan":"AF", "Aland Islands":"AX", "Albania":"AL", "Algeria":"DZ", "American Samoa":"AS","Andorra":"AD", "Angola":"AO", "Anguilla":"AI", "Antarctica":"AQ", "Antigua and Barbuda":"AG","Argentina":"AR", "Armenia":"AM", "Aruba":"AW", "Australia":"AU", "Austria":"AT","Azerbaijan":"AZ", "Bahamas":"BS", "Bahrain":"BH", "Bangladesh":"BD", "Barbados":"BB","Belarus":"BY", "Belgium":"BE", "Benin":"BJ", "Bermuda":"BM","Bhutan":"BT", "Bolivia":"BO", "Bosnia and Herzegovina":"BA", "Botswana":"BW", "Bouvet Island":"BV","Brazil":"BR", "British Indian Ocean Territory":"IO", "Brunei Darussalam":"BN", "Bulgaria":"BG", "Burkina Faso":"BF","Burundi":"BI", "Cabo Verde":"CV", "Cambodia":"KH", "Cameroon":"CM",
    "Caribbean Netherlands":"BQ", "Cayman Islands":"KY", "Central African Republic":"CF", "Chad":"TD", "Chile":"CL", "China":"CN", "Christmas Island":"CX", "Cocos (Keeling) Islands":"CC", "Colombia":"CO", "Comoros":"KM","Congo-Brazzaville":"CG", "Cook Islands":"CK", "Costa Rica":"CR", "Cote d'Ivoire":"CI", "Croatia":"HR","Cuba":"CU", "Curacao":"CW", "Cyprus":"CY", "Czech Republic":"CZ", "DR Congo-Kinshasa":"CD","Denmark":"DK", "Djibouti":"DJ", "Dominica":"DM", "Dominican Republic":"DO", "Ecuador":"EC","Egypt":"EG", "El Salvador":"SV", "Equatorial Guinea":"GQ", "Eritrea":"ER", "Estonia":"EE","Eswatini":"SZ", "Ethiopia":"ET", "Falkland Islands (Malvinas)":"FK", "Faroe Islands":"FO", "Fiji":"FJ","Finland":"FI", "France":"FR", "French Guiana":"GF", "French Polynesia":"PF", "French Southern Territories":"TF","Gabon":"GA", "Gambia":"GM", "Georgia":"GE", "Germany":"DE", "Ghana":"GH",
    "Gibraltar":"GI", "Greece":"GR", "Greenland":"GL", "Grenada":"GD", "Guadeloupe":"GP","Guam":"GU", "Guatemala":"GT", "Guernsey":"GG", "Guinea":"GN", "Guinea-Bissau":"GW","Guyana":"GY", "Haiti":"HT", "Heard Island and McDonald Islands":"HM", "Holy See (Vatican City State)":"VA", "Honduras":"HN","Hong Kong":"HK", "Hungary":"HU", "Iceland":"IS", "India":"IN", "Indonesia":"ID","Iran, Islamic Republic of":"IR", "Iraq":"IQ", "Ireland":"IE", "Isle of Man":"IM", "Israel":"IL","Italy":"IT", "Jamaica":"JM", "Japan":"JP", "Jersey":"JE", "Jordan":"JO","Kazakhstan":"KZ", "Kenya":"KE", "Kiribati":"KI", "Korea, Democratic People's Republic of":"KP", "Korea, Republic of":"KR","Kosovo":"XK", "Kuwait":"KW", "Kyrgyzstan":"KG", "Lao People's Democratic Republic":"LA", "Latvia":"LV","Lebanon":"LB", "Lesotho":"LS", "Liberia":"LR", "Libya":"LY", "Liechtenstein":"LI","Lithuania":"LT", "Luxembourg":"LU", "Macao":"MO", "Madagascar":"MG", "Malawi":"MW","Malaysia":"MY", "Maldives":"MV", "Mali":"ML", "Malta":"MT", "Marshall Islands":"MH", "Martinique":"MQ", "Mauritania":"MR", "Mauritius":"MU", "Mayotte":"YT", "Mexico":"MX",
    "Micronesia, Federated States of":"FM", "Moldova":"MD", "Monaco":"MC", "Mongolia":"MN", "Montenegro":"ME","Montserrat":"MS", "Morocco":"MA", "Mozambique":"MZ", "Myanmar":"MM", "Namibia":"NA","Nauru":"NR", "Nepal":"NP", "Netherlands":"NL", "New Caledonia":"NC", "New Zealand":"NZ","Nicaragua":"NI", "Niger":"NE", "Nigeria":"NG", "Niue":"NU", "Norfolk Island":"NF", "North Macedonia":"MK", "Northern Mariana Islands":"MP", "Norway":"NO", "Oman":"OM", "Pakistan":"PK","Palau":"PW", "Palestine, State of":"PS", "Panama":"PA", "Papua New Guinea":"PG", "Paraguay":"PY","Peru":"PE", "Philippines":"PH", "Pitcairn":"PN", "Poland":"PL", "Portugal":"PT", "Qatar":"QA", "Reunion":"RE", "Romania":"RO", "Russian Federation":"RU","Rwanda":"RW", "Saint Barthelemy":"BL", "Saint Helena, Ascension and Tristan da Cunha":"SH", "Saint Kitts and Nevis":"KN", "Saint Lucia":"LC","Saint Martin (French part)":"MF", "Saint Pierre and Miquelon":"PM", "Saint Vincent and the Grenadines":"VC", "Samoa":"WS", "San Marino":"SM","Sao Tome and Principe":"ST", "Saudi Arabia":"SA", "Senegal":"SN", "Serbia":"RS", "Seychelles":"SC",
    "Sierra Leone":"SL", "Singapore":"SG", "Sint Maarten":"SX", "Slovakia":"SK", "Slovenia":"SI","Solomon Islands":"SB", "Somalia":"SO", "South Africa":"ZA", "South Georgia and the South Sandwich Islands":"GS", "South Sudan":"SS","Spain":"ES", "Sri Lanka":"LK", "Sudan":"SD", "Suriname":"SR", "Svalbard and Jan Mayen":"SJ","Sweden":"SE", "Switzerland":"CH", "Syrian Arab Republic":"SY", "Taiwan":"TW", "Tajikistan":"TJ","Tanzania, United Republic of":"TZ", "Thailand":"TH", "Timor-Leste":"TL", "Togo":"TG", "Tokelau":"TK",
    "Tonga":"TO", "Trinidad and Tobago":"TT", "Tunisia":"TN", "Turkmenistan":"TM", "Turks and Caicos Islands":"TC","Tuvalu":"TV", "Türkiye":"TR", "Uganda":"UG", "Ukraine":"UA", "United Arab Emirates":"AE", "United States Minor Outlying Islands":"UM", "Uruguay":"UY", "Uzbekistan":"UZ","Vanuatu":"VU", "Venezuela":"VE", "Viet Nam":"VN", "Virgin Islands, British":"VG", "Virgin Islands, U.S.":"VI","Wallis and Futuna":"WF", "Western Sahara":"EH", "Yemen":"YE", "Zambia":"ZM", "Zimbabwe":"ZW"
]

def countrycode = countryMap[Country_c] ?: "US"
  
  
if(AccExist=='No')
{
  try{
def apiResponse
  POST_param = [
    
    "OrganizationName": lastValue,
    "OrganizationDEO_OrganizationType_c": "End Store",
    "OrganizationDEO_ParentAccount_Id_c": AccPartyIdValue,
    "OrganizationDEO_Store_c": StoreNumber_c,
    "AddressType": "SHIP_TO",
    "AddressLine1": AddressLine1_c,
    "AddressLine2": AddressLine2_c,
    "City": City_c,
    "State": State_c,
    "PostalCode": PostalCode_c,
    "Country": countrycode  //Country_c
  ]
  println("Payload " + POST_param)
  apiResponse = adf.webServices.CREATE_CHILD.POST(POST_param)
  println("apiResponse:   "+apiResponse.PartyNumber)
  println("Account Created:   "+apiResponse.StoreNumber_c+"  "+"Org Name:  "+apiResponse.OrganizationName)
    setAttribute('APIResponse_c',"Child Record Created Successfully with Party Number :  "+apiResponse.PartyNumber)
  }
catch(Exception e) {
    println('Exception: ' + e.getMessage())

    def fullMsg = "Failed: " + e.getMessage()

    if (fullMsg.length() > 1500) {
        fullMsg = fullMsg.substring(0, 1480) + "...(truncated)"
    }

    setAttribute('APIResponse_c', fullMsg)
}
}
else if(AccExist=='Yes')
{
  setAttribute('APIResponse_c', "A combination of the Child Name and Bill to Party Number already exists, so the Child cannot be created")
}
}
//search with the store number in the organization with the same parent number (bill to customer) , if found search for the QBE record which has the combination 
//of again this store number and parent number(bill to customer) and update the field value with this combination the child record is already existed else update the comment as child is created and party number
